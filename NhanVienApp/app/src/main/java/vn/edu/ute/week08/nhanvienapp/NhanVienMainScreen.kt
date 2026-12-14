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

@Composable
fun NhanVienMainScreen(
    staffId: String,
    branch: String,
    onLogout: () -> Unit
) {
    var currentTab by remember { mutableStateOf(NhanVienTab.HOME) }
    var subScreen by remember { mutableStateOf(NhanVienSubScreen.NONE) }

    var booksState by remember { mutableStateOf(SampleNhanVienData.books) }
    var selectedBookIds by remember { mutableStateOf(listOf(SampleNhanVienData.books.first().id)) }
    var onlineOrders by remember { mutableStateOf(SampleNhanVienData.initialOnlineOrders) }
    var selectedOrderId by remember { mutableStateOf(SampleNhanVienData.initialOnlineOrders.first().id) }
    var returnLoans by remember { mutableStateOf(SampleNhanVienData.initialReturnLoans) }
    var transactions by remember { mutableStateOf(SampleNhanVienData.initialTransactions) }
    var customersList by remember { mutableStateOf(SampleNhanVienData.customers) }

    // Fetch data asynchronously from NhanVienRepository
    LaunchedEffect(Unit) {
        booksState = NhanVienRepository.getBooks()
        onlineOrders = NhanVienRepository.getOnlineOrders()
        returnLoans = NhanVienRepository.getReturnLoans()
        transactions = NhanVienRepository.getTransactions()
        customersList = NhanVienRepository.getCustomers()
    }

    // Payment state for ConfirmPayment screen
    var pendingPaymentTitle by remember { mutableStateOf("Bảng kê chi tiết các khoản thu") }
    var pendingRentalFee by remember { mutableLongStateOf(65_000L) }
    var pendingDeposit by remember { mutableLongStateOf(200_000L) }
    var pendingDiscount by remember { mutableLongStateOf(10_000L) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun notify(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val pendingOrdersCount = onlineOrders.count { it.status == OrderStatus.CHO_DUYET }
    val dueTodayCount = returnLoans.count { !it.isReturned && it.overdueDays == 0 }
    val overdueCount = returnLoans.count { !it.isReturned && it.overdueDays > 0 }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (subScreen == NhanVienSubScreen.NONE) {
                BottomBar4Items(
                    currentTab = currentTab,
                    onSelectTab = { currentTab = it }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (subScreen != NhanVienSubScreen.NONE) {
                when (subScreen) {
                    NhanVienSubScreen.STAFF_PROFILE -> HoSoNhanVienScreen(
                        staffId = staffId,
                        branch = branch,
                        onBack = { subScreen = NhanVienSubScreen.NONE },
                        onOpenTransactionHistory = { subScreen = NhanVienSubScreen.TRANSACTION_HISTORY },
                        onLogout = onLogout
                    )

                    NhanVienSubScreen.CUSTOMER_LOOKUP -> TraCuuKhachHangScreen(
                        customersList = customersList,
                        ordersList = onlineOrders,
                        loansList = returnLoans,
                        onBack = { subScreen = NhanVienSubScreen.NONE },
                        onOpenOrderDetail = { orderId ->
                            selectedOrderId = orderId
                            subScreen = NhanVienSubScreen.ORDER_DETAIL
                        },
                        onCreateOrderForCustomer = { customer ->
                            subScreen = NhanVienSubScreen.NONE
                            currentTab = NhanVienTab.RENT_AT_COUNTER
                            notify("Đã chọn khách hàng ${customer.name} để tạo đơn mới")
                        }
                    )

                    NhanVienSubScreen.ORDER_DETAIL -> {
                        val order = onlineOrders.firstOrNull { it.id == selectedOrderId } ?: onlineOrders.first()
                        ChiTietDonThueScreen(
                            order = order,
                            onBack = { subScreen = NhanVienSubScreen.NONE },
                            onApproveOrder = { id ->
                                onlineOrders = onlineOrders.map {
                                    if (it.id == id) it.copy(status = OrderStatus.SAN_SANG) else it
                                }
                                notify("Đã duyệt đơn $id · Sẵn sàng giao")
                            },
                            onRejectOrder = { id, reason ->
                                onlineOrders = onlineOrders.map {
                                    if (it.id == id) it.copy(status = OrderStatus.DA_TU_CHOI, rejectReason = reason) else it
                                }
                                notify("Đã từ chối đơn $id")
                            },
                            onGoHandover = { subScreen = NhanVienSubScreen.CONFIRM_HANDOVER }
                        )
                    }

                    NhanVienSubScreen.CONFIRM_HANDOVER -> {
                        val order = onlineOrders.firstOrNull { it.id == selectedOrderId } ?: onlineOrders.first()
                        XacNhanGiaoSachScreen(
                            order = order,
                            onBack = { subScreen = NhanVienSubScreen.ORDER_DETAIL },
                            onConfirmHandover = {
                                onlineOrders = onlineOrders.map {
                                    if (it.id == order.id) it.copy(status = OrderStatus.DA_GIAO) else it
                                }
                                transactions = listOf(
                                    TransactionRecord(
                                        code = order.id,
                                        timeText = "10/10/2026 · 09:35",
                                        customerName = order.customerName,
                                        bookCount = order.books.size,
                                        amountText = formatVnd(order.paidAmount),
                                        status = TxStatus.DANG_THUE
                                    )
                                ) + transactions
                                subScreen = NhanVienSubScreen.NONE
                                currentTab = NhanVienTab.HOME
                                notify("Đã xác nhận giao sách cho ${order.customerName}")
                            }
                        )
                    }

                    NhanVienSubScreen.CONFIRM_PAYMENT -> XacNhanThanhToanScreen(
                        title = pendingPaymentTitle,
                        rentalFee = pendingRentalFee,
                        depositFee = pendingDeposit,
                        discountFee = pendingDiscount,
                        onBack = { subScreen = NhanVienSubScreen.NONE },
                        onPaid = { totalCollected, methodName ->
                            transactions = listOf(
                                TransactionRecord(
                                    code = "#TH-${(20261100..20261199).random()}",
                                    timeText = "10/10/2026 · 09:30",
                                    customerName = "Khách tại quầy ($methodName)",
                                    bookCount = selectedBookIds.size.coerceAtLeast(1),
                                    amountText = formatVnd(totalCollected),
                                    status = TxStatus.CHO_GIAO
                                )
                            ) + transactions
                            subScreen = NhanVienSubScreen.NONE
                            currentTab = NhanVienTab.HOME
                            notify("Đã thu ${formatVnd(totalCollected)} qua $methodName")
                        }
                    )

                    NhanVienSubScreen.TRANSACTION_HISTORY -> LichSuGiaoDichScreen(
                        transactions = transactions,
                        onBack = { subScreen = NhanVienSubScreen.NONE }
                    )

                    NhanVienSubScreen.NONE -> Unit
                }
            } else {
                when (currentTab) {
                    NhanVienTab.HOME -> TrangChuNhanVienScreen(
                        staffId = staffId,
                        branch = branch,
                        pendingOrdersCount = pendingOrdersCount,
                        dueTodayCount = dueTodayCount,
                        overdueCount = overdueCount,
                        onlineOrders = onlineOrders,
                        returnLoans = returnLoans,
                        onQuickAction = { actionIdx ->
                            when (actionIdx) {
                                0 -> subScreen = NhanVienSubScreen.CUSTOMER_LOOKUP
                                1 -> currentTab = NhanVienTab.RENT_AT_COUNTER
                                2 -> currentTab = NhanVienTab.ONLINE_ORDERS
                                3 -> currentTab = NhanVienTab.RETURN_FINE
                                4 -> subScreen = NhanVienSubScreen.TRANSACTION_HISTORY
                            }
                        },
                        onOpenOrderDetail = { orderId ->
                            selectedOrderId = orderId
                            subScreen = NhanVienSubScreen.ORDER_DETAIL
                        },
                        onOpenReturnTab = { currentTab = NhanVienTab.RETURN_FINE },
                        onOpenProfile = { subScreen = NhanVienSubScreen.STAFF_PROFILE },
                        onLogout = onLogout
                    )

                    NhanVienTab.RENT_AT_COUNTER -> ChoThueTaiQuayScreen(
                        books = booksState,
                        selectedBookIds = selectedBookIds,
                        onToggleBook = { book ->
                            selectedBookIds = if (book.id in selectedBookIds) {
                                selectedBookIds - book.id
                            } else {
                                selectedBookIds + book.id
                            }
                        },
                        onCheckout = { customerName, phone, days, totalNow, rentalFee, depositFee ->
                            if (customerName.isBlank() || phone.isBlank()) {
                                notify("Vui lòng nhập tên và số điện thoại khách hàng")
                                return@ChoThueTaiQuayScreen
                            }
                            booksState = booksState.map { item ->
                                if ((item.id in selectedBookIds) && item.stockCount > 0) {
                                    item.copy(stockCount = item.stockCount - 1)
                                } else {
                                    item
                                }
                            }
                            val chosenBooks = booksState.filter { it.id in selectedBookIds }
                            val newOrder = OnlineOrder(
                                id = "#TH-${(20261100..20261199).random()}",
                                createdAt = "09:30 · 10/10/2026",
                                customerName = customerName.trim(),
                                customerPhone = phone.trim(),
                                address = "Tại quầy · $branch",
                                rentalPeriod = "10–17/10/2026",
                                days = days,
                                books = chosenBooks,
                                depositCollected = depositFee,
                                paidAmount = totalNow,
                                status = OrderStatus.SAN_SANG
                            )
                            onlineOrders = listOf(newOrder) + onlineOrders
                            pendingPaymentTitle = "Bảng kê chi tiết các khoản thu"
                            pendingRentalFee = rentalFee
                            pendingDeposit = depositFee
                            pendingDiscount = 10_000L
                            subScreen = NhanVienSubScreen.CONFIRM_PAYMENT
                        },
                        onOpenProfile = { subScreen = NhanVienSubScreen.STAFF_PROFILE }
                    )

                    NhanVienTab.ONLINE_ORDERS -> DuyetDonOnlineScreen(
                        orders = onlineOrders,
                        onApprove = { orderId ->
                            scope.launch {
                                NhanVienRepository.approveOrder(orderId)
                            }
                            onlineOrders = onlineOrders.map {
                                if (it.id == orderId) it.copy(status = OrderStatus.SAN_SANG) else it
                            }
                            notify("Đã duyệt đơn $orderId · Sẵn sàng giao")
                        },
                        onReject = { orderId, reason ->
                            if (reason.isBlank()) {
                                notify("Vui lòng nhập lý do từ chối đơn")
                                return@DuyetDonOnlineScreen
                            }
                            scope.launch {
                                NhanVienRepository.rejectOrder(orderId, reason)
                            }
                            onlineOrders = onlineOrders.map {
                                if (it.id == orderId) {
                                    it.copy(status = OrderStatus.DA_TU_CHOI, rejectReason = reason.trim())
                                } else {
                                    it
                                }
                            }
                            notify("Đã từ chối đơn $orderId")
                        },
                        onOpenDetail = { orderId ->
                            selectedOrderId = orderId
                            subScreen = NhanVienSubScreen.ORDER_DETAIL
                        },
                        onOpenProfile = { subScreen = NhanVienSubScreen.STAFF_PROFILE }
                    )

                    NhanVienTab.RETURN_FINE -> TraSachVaTinhPhatScreen(
                        loans = returnLoans,
                        onConfirmReturn = { loanCode, totalFine, refundAmount ->
                            returnLoans = returnLoans.map {
                                if (it.loanCode == loanCode) it.copy(isReturned = true) else it
                            }
                            val updatedLoan = returnLoans.firstOrNull { it.loanCode == loanCode }
                            transactions = listOf(
                                TransactionRecord(
                                    code = loanCode,
                                    timeText = "10/10/2026 · 09:41",
                                    customerName = updatedLoan?.customerName ?: "Khách trả sách",
                                    bookCount = 1,
                                    amountText = if (totalFine > 0) "Phạt: ${formatVnd(totalFine)}" else "Hoàn cọc: ${formatVnd(refundAmount)}",
                                    status = TxStatus.HOAN_TAT,
                                    isPenalty = totalFine > 0
                                )
                            ) + transactions
                            notify("Đã xác nhận trả sách $loanCode & hoàn ${formatVnd(refundAmount)}")
                        },
                        onOpenProfile = { subScreen = NhanVienSubScreen.STAFF_PROFILE }
                    )
                }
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
