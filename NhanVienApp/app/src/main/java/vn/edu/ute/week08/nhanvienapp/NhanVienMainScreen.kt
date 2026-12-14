package vn.edu.ute.week08.nhanvienapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import androidx.compose.material3.Button

@Composable
fun NhanVienMainScreen(
    staffId: String,
    branch: String,
    onLogout: () -> Unit
) {
    var currentTab by remember { mutableStateOf(NhanVienTab.HOME) }
    var subScreen by remember { mutableStateOf(NhanVienSubScreen.NONE) }
    var booksState by remember { mutableStateOf(emptyList<BookItem>()) }
    var selectedBookIds by remember { mutableStateOf(emptyList<String>()) }
    var onlineOrders by remember { mutableStateOf(emptyList<OnlineOrder>()) }
    var selectedOrderId by remember { mutableStateOf("") }
    var returnLoans by remember { mutableStateOf(emptyList<ReturnLoanItem>()) }
    var transactions by remember { mutableStateOf(emptyList<TransactionRecord>()) }
    var customersList by remember { mutableStateOf(emptyList<CustomerProfile>()) }
    var pendingCustomer by remember { mutableStateOf<CustomerProfile?>(null) }
    var pendingRenter by remember { mutableStateOf<CounterRenter?>(null) }
    var pendingDays by remember { mutableStateOf(7) }
    var pendingIds by remember { mutableStateOf(emptyList<String>()) }
    var pendingRentalFee by remember { mutableLongStateOf(0L) }
    var pendingDeposit by remember { mutableLongStateOf(0L) }
    var busy by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var initialized by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun notify(msg: String) { scope.launch { snackbarHostState.currentSnackbarData?.dismiss(); snackbarHostState.showSnackbar(msg) } }
    suspend fun refresh() {
        val w = NhanVienRepository.workspace()
        booksState=w.books; onlineOrders=w.orders; returnLoans=w.loans; transactions=w.transactions; customersList=w.customers
        initialized=true; loadError=null
    }
    fun handleError(e: Exception) {
        if ((e as? StaffApiException)?.status == 401) { onLogout(); return }
        loadError=e.message ?: "Không kết nối được API"
        notify(loadError ?: "Lỗi")
    }
    fun runAction(message: String, action: suspend () -> Unit) {
        if (busy) { notify("Đang xử lý, vui lòng thử lại"); return }
        busy=true
        scope.launch {
            try { action(); notify(message); refresh() }
            catch(e: CancellationException) { throw e }
            catch(e: Exception) { handleError(e) }
            finally { busy=false }
        }
    }
    fun reload() = runAction("Đã tải dữ liệu", {})
    LaunchedEffect(Unit) {
        while (true) {
            if (!busy) {
                busy=true
                try { refresh() }
                catch(e: CancellationException) { throw e }
                catch(e: Exception) { handleError(e) }
                finally { busy=false }
            }
            delay(15000)
        }
    }
    val pendingOrdersCount = onlineOrders.count { it.status == OrderStatus.CHO_DUYET }
    val dueTodayCount = returnLoans.count { !it.isReturned && it.dueDate == it.returnDate }
    val overdueCount = returnLoans.count { !it.isReturned && it.overdueDays > 0 }
    fun approve(id: String) = runAction("Đã duyệt đơn $id") { NhanVienRepository.approveOrder(id) }
    fun reject(id: String, reason: String) {
        if (reason.isBlank()) { notify("Vui lòng nhập lý do từ chối"); return }
        runAction("Đã từ chối đơn $id") { NhanVienRepository.rejectOrder(id, reason) }
    }
    fun openOrder(id: String) { selectedOrderId=id; subScreen=NhanVienSubScreen.ORDER_DETAIL }
    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }, bottomBar = {
        if (subScreen == NhanVienSubScreen.NONE) BottomBar4Items(currentTab, { currentTab=it })
    }) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            if (!initialized || loadError != null) {
                Column(Modifier.align(Alignment.Center).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(loadError ?: "Đang tải dữ liệu...")
                    Button(onClick = { reload() }, enabled = !busy) { Text("Tải lại") }
                    Button(onClick = onLogout) { Text("Đăng xuất") }
                }
            } else if (subScreen != NhanVienSubScreen.NONE) {
                when(subScreen) {
                    NhanVienSubScreen.STAFF_PROFILE -> HoSoNhanVienScreen(staffId=staffId, branch=branch, onBack={subScreen=NhanVienSubScreen.NONE}, onOpenTransactionHistory={subScreen=NhanVienSubScreen.TRANSACTION_HISTORY}, onLogout=onLogout)
                    NhanVienSubScreen.CUSTOMER_LOOKUP -> TraCuuKhachHangScreen(customersList=customersList, ordersList=onlineOrders, loansList=returnLoans, onBack={subScreen=NhanVienSubScreen.NONE}, onOpenOrderDetail={openOrder(it)}, onCreateOrderForCustomer={ c ->
                        if (!c.active) notify("Tài khoản khách hàng đã khóa") else { pendingCustomer=c; pendingRenter=CounterRenter(customerId=c.id); subScreen=NhanVienSubScreen.NONE; currentTab=NhanVienTab.RENT_AT_COUNTER }
                    })
                    NhanVienSubScreen.ORDER_DETAIL -> {
                        val order=onlineOrders.firstOrNull { it.id==selectedOrderId }
                        if(order!=null) ChiTietDonThueScreen(order=order,onBack={subScreen=NhanVienSubScreen.NONE},onApproveOrder={approve(it)},onRejectOrder={id,reason->reject(id,reason)},onGoHandover={subScreen=NhanVienSubScreen.CONFIRM_HANDOVER})
                        else Button(onClick={subScreen=NhanVienSubScreen.NONE}) {Text("Không tìm thấy đơn · Quay lại")}
                    }
                    NhanVienSubScreen.CONFIRM_HANDOVER -> {
                        val order=onlineOrders.firstOrNull { it.id==selectedOrderId }
                        if(order!=null) XacNhanGiaoSachScreen(order=order,onBack={subScreen=NhanVienSubScreen.ORDER_DETAIL},onConfirmHandover={
                            runAction("Đã xác nhận thu tiền và giao sách") { NhanVienRepository.handover(order.id,(order.payable-order.paidAmount).coerceAtLeast(0L)); subScreen=NhanVienSubScreen.NONE; currentTab=NhanVienTab.HOME }
                        }) else Button(onClick={subScreen=NhanVienSubScreen.NONE}) {Text("Quay lại")}
                    }
                    NhanVienSubScreen.CONFIRM_PAYMENT -> XacNhanThanhToanScreen(title="Xác nhận thu tiền và giao sách tại quầy", rentalFee=pendingRentalFee, depositFee=pendingDeposit, discountFee=0L,onBack={subScreen=NhanVienSubScreen.NONE},onPaid={total,method ->
                        val c=pendingRenter
                        if(c==null) notify("Chưa nhập khách thuê") else runAction("Đã lưu đơn thuê tại quầy") {
                            NhanVienRepository.counter(c,pendingIds,pendingDays,total,if(method.startsWith("Tiền mặt")) "CASH" else "BANK_TRANSFER")
                            selectedBookIds=emptyList(); pendingCustomer=null; pendingRenter=null; pendingDays=7; subScreen=NhanVienSubScreen.NONE; currentTab=NhanVienTab.HOME
                        }
                    })
                    NhanVienSubScreen.TRANSACTION_HISTORY -> LichSuGiaoDichScreen(transactions=transactions,onBack={subScreen=NhanVienSubScreen.NONE})
                    NhanVienSubScreen.NONE -> Unit
                }
            } else when(currentTab) {
                NhanVienTab.HOME -> TrangChuNhanVienScreen(staffId=staffId,branch=branch,pendingOrdersCount=pendingOrdersCount,dueTodayCount=dueTodayCount,overdueCount=overdueCount,onlineOrders=onlineOrders,returnLoans=returnLoans,onQuickAction={idx->
                    when(idx) { 0->subScreen=NhanVienSubScreen.CUSTOMER_LOOKUP; 1->currentTab=NhanVienTab.RENT_AT_COUNTER; 2->currentTab=NhanVienTab.ONLINE_ORDERS; 3->currentTab=NhanVienTab.RETURN_FINE; 4->subScreen=NhanVienSubScreen.TRANSACTION_HISTORY }
                },onOpenOrderDetail={openOrder(it)},onOpenReturnTab={currentTab=NhanVienTab.RETURN_FINE},onOpenProfile={subScreen=NhanVienSubScreen.STAFF_PROFILE},onLogout=onLogout)
                NhanVienTab.RENT_AT_COUNTER -> ChoThueTaiQuayScreen(books=booksState,selectedBookIds=selectedBookIds,selectedCustomer=pendingCustomer,initialRenter=pendingRenter,initialDays=pendingDays,onToggleBook={book->
                    if(book.id in selectedBookIds) selectedBookIds=selectedBookIds-book.id else if(book.stockCount>0) selectedBookIds=selectedBookIds+book.id else notify("Sách đã hết")
                },onCheckout={renter,days,_,rent,deposit ->
                    val c=customersList.firstOrNull { it.active && it.id.equals(renter.customerId,ignoreCase=true) }
                    if(renter.isGuest && (renter.guestName.isBlank() || renter.guestName.length>100 || renter.guestPhone.length>15 || !Regex("[+]?[0-9]{8,15}").matches(renter.guestPhone))) notify("Nhập họ tên và số điện thoại hợp lệ của khách thuê")
                    else if(!renter.isGuest && c==null) notify("Nhập đúng mã khách hàng đang hoạt động hoặc chọn khách vãng lai")
                    else if(selectedBookIds.isEmpty()) notify("Chọn ít nhất một sách")
                    else { pendingCustomer=c; pendingRenter=if(renter.isGuest) renter else CounterRenter(customerId=c!!.id); pendingIds=selectedBookIds.toList(); pendingDays=days; pendingRentalFee=rent; pendingDeposit=deposit; subScreen=NhanVienSubScreen.CONFIRM_PAYMENT }
                },onOpenProfile={subScreen=NhanVienSubScreen.STAFF_PROFILE})
                NhanVienTab.ONLINE_ORDERS -> DuyetDonOnlineScreen(orders=onlineOrders.filter { it.orderSource != "COUNTER" },onApprove={approve(it)},onReject={id,reason->reject(id,reason)},onOpenDetail={openOrder(it)},onOpenProfile={subScreen=NhanVienSubScreen.STAFF_PROFILE})
                NhanVienTab.RETURN_FINE -> TraSachVaTinhPhatScreen(loans=returnLoans,onConfirmReturn={id,fine,refund,condition,note->
                    runAction("Đã ghi nhận trả sách và quyết toán đơn $id") { NhanVienRepository.settleReturn(id,condition,note,fine,refund) }
                },onOpenProfile={subScreen=NhanVienSubScreen.STAFF_PROFILE})
            }
        }
    }
}

@Composable
private fun BottomBar4Items(
    currentTab: NhanVienTab,
    onSelectTab: (NhanVienTab) -> Unit
) {
    Surface(
        color = CardWhite,
        border = BorderStroke(1.dp, SoftBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomItem(
                label = "Trang chủ",
                icon = Icons.Default.Home,
                selected = currentTab == NhanVienTab.HOME,
                onClick = { onSelectTab(NhanVienTab.HOME) }
            )
            BottomItem(
                label = "Cho thuê tại quầy",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                selected = currentTab == NhanVienTab.RENT_AT_COUNTER,
                onClick = { onSelectTab(NhanVienTab.RENT_AT_COUNTER) }
            )
            BottomItem(
                label = "Đơn online",
                icon = Icons.Default.AssignmentTurnedIn,
                selected = currentTab == NhanVienTab.ONLINE_ORDERS,
                onClick = { onSelectTab(NhanVienTab.ONLINE_ORDERS) }
            )
            BottomItem(
                label = "Trả sách",
                icon = Icons.Default.Autorenew,
                selected = currentTab == NhanVienTab.RETURN_FINE,
                onClick = { onSelectTab(NhanVienTab.RETURN_FINE) }
            )
        }
    }
}

@Composable
private fun BottomItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) ForestGreen else TextSecondary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = color,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
