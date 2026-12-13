package com.thuvienlasach.khachhang.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.thuvienlasach.khachhang.models.Sach
import com.thuvienlasach.khachhang.network.ApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

private val leaf = Color(0xFF176854)
private val darkLeaf = Color(0xFF124D3D)
private val cream = Color(0xFFF6F8F4)
private fun money(value: Int) = NumberFormat.getNumberInstance(Locale("vi", "VN")).format(value) + " đ"
private fun dateText(s: String) = if(s.isBlank() || s == "null") "Chưa cập nhật" else s.replace("T", " ").take(16)
private fun statusVN(status: String) = when (status) {
    "PENDING" -> "Chờ xác nhận"
    "APPROVED" -> "Đã duyệt"
    "ACTIVE" -> "Đang thuê"
    "RETURNED" -> "Đã trả"
    "CANCELLED" -> "Đã hủy"
    "REJECTED" -> "Bị từ chối"
    "OVERDUE" -> "Quá hạn"
    else -> status
}

@Composable
private fun Frame(title: String, onBack: () -> Unit, body: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(cream).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = darkLeaf, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text("Quay lại", color = darkLeaf, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(6.dp))
            Text(title, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = darkLeaf)
        }
        body()
        Spacer(Modifier.height(15.dp))
    }
}
@Composable
private fun StatusView(busy: Boolean, error: String, onRetry: () -> Unit) {
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (error.isNotBlank()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFAD3B35), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Không tải được: $error", color = Color(0xFFAD3B35), fontSize = 13.sp)
        }
        TextButton(onClick = onRetry) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = leaf, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Thử lại", color = leaf)
        }
    }
}
@Composable
private fun BookItem(book: Sach, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            BookCover(book.anhBia, Modifier.size(width = 74.dp, height = 100.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(book.tenSach, fontWeight = FontWeight.Bold, color = darkLeaf, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(book.tacGia, fontSize = 12.sp, color = Color.Gray)
                Text(book.theLoai, fontSize = 12.sp, color = leaf)
                Text("${money(book.giaThue)}/ngày", color = leaf, fontWeight = FontWeight.Medium)
            }
            Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null, tint = leaf, modifier = Modifier.size(24.dp))
        }
    }
}
@Composable
fun BookCollectionPage(favorites: Boolean, onBack: () -> Unit, onBook: (Int) -> Unit, notify: (String) -> Unit) {
    var reload by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var books by remember { mutableStateOf<List<Sach>>(emptyList()) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(favorites, reload) {
        busy = true; error = ""
        try { books = if (favorites) ApiService.sachYeuThich() else ApiService.goiYSach() }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = e.message.orEmpty() }
        finally { busy = false }
    }
    Frame(if (favorites) "Sách yêu thích" else "Gợi ý đọc sách", onBack) {
        Text(if (favorites) "Những cuốn sách đã lưu" else "Sách được độc giả quan tâm", color = Color.Gray)
        StatusView(busy, error) { reload++ }
        if (!busy && error.isBlank() && books.isEmpty()) Text("Chưa có sách nào.")
        books.forEach { book ->
            BookItem(book) { onBook(book.bookId) }
            if (favorites) TextButton(onClick = {
                scope.launch { try { ApiService.boYeuThich(book.bookId); reload++ } catch (e: Exception) { notify(e.message.orEmpty()) } }
            }) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Bỏ yêu thích · ${book.tenSach}", color = Color(0xFFE53935))
            }
        }
    }
}

@Composable
fun BookDetailPage(
    id: Int,
    onBack: () -> Unit,
    onCart: () -> Unit,
    notify: (String) -> Unit,
    isGuest: Boolean = false,
    onLoginRequired: () -> Unit = {}
) {
    var reload by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var data by remember { mutableStateOf<JSONObject?>(null) }
    var quantity by remember { mutableIntStateOf(1) }
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(id, reload) {
        busy = true; error = ""
        try { data = ApiService.chiTietSach(id); if (!isGuest && reload == 0) try { ApiService.luotXem(id) } catch (_: Exception) {} }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = e.message.orEmpty() }
        finally { busy = false }
    }
    Frame("Chi tiết sách", onBack) {
        StatusView(busy, error) { reload++ }
        val item = data?.optJSONObject("book")
        if (!busy && error.isBlank() && item != null) {
            val book = ApiService.parseBook(item)
            Row(verticalAlignment = Alignment.CenterVertically) {
                BookCover(book.anhBia, Modifier.size(width = 135.dp, height = 185.dp))
                Spacer(Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(book.tenSach, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkLeaf)
                    Text(book.tacGia, color = Color.Gray)
                    Text(book.theLoai, color = leaf)
                    Text("Thuê ${money(book.giaThue)}/ngày", fontWeight = FontWeight.Bold, color = leaf)
                    Text("Đặt cọc ${money(book.tienCoc)}")
                    Text("Còn ${book.soLuongCon} cuốn")
                }
            }
            Text("Giới thiệu", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = darkLeaf)
            Text(book.moTa.ifBlank { "Chưa có thông tin mô tả." })
            if (isGuest) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE4F2E9))) {
                    Text(
                        "Bạn đang xem với tư cách khách. Đăng nhập hoặc đăng ký khi muốn thuê sách, lưu yêu thích hay viết đánh giá.",
                        modifier = Modifier.fillMaxWidth().padding(12.dp), color = darkLeaf
                    )
                }
                Button(
                    onClick = onLoginRequired,
                    enabled = book.soLuongCon > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = leaf),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (book.soLuongCon > 0) "Đăng nhập để thuê sách" else "Sách đang tạm hết") }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Số lượng: ", fontWeight = FontWeight.Medium)
                    OutlinedButton(onClick = { if (quantity > 1) quantity-- }) {
                        Icon(Icons.Default.Remove, contentDescription = "Giảm", modifier = Modifier.size(16.dp))
                    }
                    Text(" $quantity ", fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { if (quantity < minOf(10,book.soLuongCon)) quantity++ }) {
                        Icon(Icons.Default.Add, contentDescription = "Tăng", modifier = Modifier.size(16.dp))
                    }
                }
                Button(onClick = {
                    scope.launch { try { ApiService.themGioHang(id, quantity); notify("Đã thêm vào giỏ hàng"); onCart() } catch(e:Exception){notify(e.message.orEmpty())} }
                }, enabled = book.soLuongCon > 0, colors = ButtonDefaults.buttonColors(containerColor = leaf), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Thêm vào giỏ hàng")
                }
                OutlinedButton(onClick = {
                    scope.launch { try { ApiService.yeuThich(id); notify("Đã lưu sách yêu thích") } catch(e:Exception){notify(e.message.orEmpty())} }
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = leaf, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lưu sách yêu thích", color = leaf)
                }
            }
            HorizontalDivider()
            Text("Đánh giá của độc giả", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkLeaf)
            val reviews = data?.optJSONArray("reviews") ?: JSONArray()
            if (reviews.length() == 0) Text("Chưa có đánh giá.")
            for (i in 0 until reviews.length()) {
                val r = reviews.getJSONObject(i)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val score = r.optInt("Rating", 1)
                    repeat(5) { index ->
                        Icon(
                            imageVector = if (index < score) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = null,
                            tint = if (index < score) Color(0xFFFFB800) else Color.LightGray,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(r.optString("FullName"), fontWeight = FontWeight.Medium)
                }
                Text(r.optString("Comment"), color = Color.Gray)
            }
            if (!isGuest) {
                HorizontalDivider()
                Text("Viết đánh giá (sau khi đã thuê sách)", fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { score ->
                        FilterChip(
                            selected = rating == score,
                            onClick = { rating = score },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("$score ")
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFB800), modifier = Modifier.size(14.dp))
                                }
                            }
                        )
                    }
                }
                OutlinedTextField(value=comment,onValueChange={comment=it.take(1000)},label={Text("Nhận xét")},modifier=Modifier.fillMaxWidth(),minLines=2)
                Button(onClick={scope.launch {
                    try{ApiService.danhGia(id,rating,comment);comment="";notify("Đã gửi đánh giá");reload++}
                    catch(e:Exception){notify(e.message.orEmpty())}
                }}){
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gửi đánh giá")
                }
            } else {
                Text("Đăng nhập và thuê sách để có thể gửi đánh giá.", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun CartPage(onBack: () -> Unit, onSuccess: () -> Unit, notify: (String) -> Unit) {
    var reload by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var items by remember { mutableStateOf(JSONArray()) }
    var days by remember { mutableStateOf("3") }
    var code by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("AT_COUNTER") }
    var submitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(reload) {
        busy=true;error=""
        try{items=ApiService.gioHang()}catch(e:CancellationException){throw e}
        catch(e:Exception){error=e.message.orEmpty()}finally{busy=false}
    }
    Frame("Giỏ hàng của tôi", onBack) {
        StatusView(busy,error){reload++}
        if(!busy && error.isBlank() && items.length()==0) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.RemoveShoppingCart, contentDescription = null, modifier = Modifier.size(54.dp), tint = Color.Gray)
                Spacer(Modifier.height(8.dp))
                Text("Giỏ hàng trống. Hãy chọn sách để thuê nhé!", color = Color.Gray)
            }
        }
        for(i in 0 until items.length()){
            val item=items.getJSONObject(i)
            val bookId=item.optInt("BookId");val qty=item.optInt("Quantity")
            Card(colors=CardDefaults.cardColors(containerColor=Color.White),modifier=Modifier.fillMaxWidth()){
                Row(Modifier.padding(10.dp), verticalAlignment=Alignment.CenterVertically){
                    BookCover(item.optString("CoverUrl"),Modifier.size(65.dp,86.dp));Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)){
                        Text(item.optString("Title"),fontWeight=FontWeight.Bold)
                        Text("${money(item.optInt("RentalPricePerDay"))}/ngày",color=leaf,fontSize=13.sp)
                        Text("Cọc: ${money(item.optInt("DepositAmount"))}",fontSize=12.sp)
                        Row(verticalAlignment=Alignment.CenterVertically){
                            TextButton(onClick={scope.launch{try{if(qty==1)ApiService.xoaGioHang(bookId) else ApiService.themGioHang(bookId,qty-1);reload++}catch(e:Exception){notify(e.message.orEmpty())}}}){
                                Icon(Icons.Default.Remove, contentDescription = "Giảm", modifier = Modifier.size(16.dp))
                            }
                            Text("$qty")
                            TextButton(onClick={scope.launch{try{ApiService.themGioHang(bookId,qty+1);reload++}catch(e:Exception){notify(e.message.orEmpty())}}}){
                                Icon(Icons.Default.Add, contentDescription = "Tăng", modifier = Modifier.size(16.dp))
                            }
                            TextButton(onClick={scope.launch{try{ApiService.xoaGioHang(bookId);reload++}catch(e:Exception){notify(e.message.orEmpty())}}}){
                                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Xóa", color = Color(0xFFD32F2F))
                            }
                        }
                    }
                }
            }
        }
        if(items.length()>0 && !busy) {
            OutlinedTextField(
                value=days,
                onValueChange={days=it.filter(Char::isDigit).take(2)},
                label={Text("Số ngày thuê (1–30)")},
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = leaf) },
                singleLine=true,
                modifier=Modifier.fillMaxWidth()
            )
            val dayCount=days.toIntOrNull()?:0
            val rental=(0 until items.length()).sumOf{val v=items.getJSONObject(it);v.optInt("Quantity")*v.optInt("RentalPricePerDay")*dayCount}
            val deposit=(0 until items.length()).sumOf{val v=items.getJSONObject(it);v.optInt("Quantity")*v.optInt("DepositAmount")}
            Text("Tiền thuê tạm tính: ${money(rental)}",fontWeight=FontWeight.Bold)
            Text("Tiền đặt cọc: ${money(deposit)}")
            Text("Tổng tạm tính: ${money(rental+deposit)}",fontWeight=FontWeight.Bold,color=leaf)
            Text("Thanh toán",fontWeight=FontWeight.Medium)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                FilterChip(
                    selected=method=="AT_COUNTER",
                    onClick={method="AT_COUNTER"},
                    label={
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tại quầy")
                        }
                    }
                )
                FilterChip(
                    selected=method=="BANK_TRANSFER",
                    onClick={method="BANK_TRANSFER"},
                    label={
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Chuyển khoản")
                        }
                    }
                )
            }
            Text("Thanh toán được nhân viên xác nhận; chưa có cổng thanh toán tự động.",fontSize=12.sp,color=Color.Gray)
            OutlinedTextField(
                value=code,
                onValueChange={code=it.take(30)},
                label={Text("Mã giảm giá (nếu có)")},
                leadingIcon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = leaf) },
                modifier=Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value=note,
                onValueChange={note=it.take(500)},
                label={Text("Ghi chú")},
                leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null, tint = leaf) },
                modifier=Modifier.fillMaxWidth()
            )
            Button(onClick={scope.launch{
                submitting=true
                try{val r=ApiService.datThue(dayCount,method,code,note);notify("Đã gửi đơn #${r.optInt("orderId")}. Chờ nhân viên duyệt.");onSuccess()}
                catch(e:Exception){notify(e.message.orEmpty())}finally{submitting=false}
            }},enabled=dayCount in 1..30 && !submitting,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=leaf)){
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if(submitting)"Đang gửi..." else "Gửi yêu cầu thuê sách")
            }
        }
    }
}

@Composable
fun OrdersPage(onBack:()->Unit,onDetails:(Int)->Unit,notify:(String)->Unit){
    var reload by remember{mutableIntStateOf(0)};var busy by remember{mutableStateOf(true)}
    var error by remember{mutableStateOf("")};var orders by remember{mutableStateOf(JSONArray())}
    val scope=rememberCoroutineScope()
    var confirmCancel by remember { mutableIntStateOf(0) }
    LaunchedEffect(reload){busy=true;error="";try{orders=ApiService.danhSachDon()}catch(e:CancellationException){throw e}catch(e:Exception){error=e.message.orEmpty()}finally{busy=false}}
    if(confirmCancel > 0) AlertDialog(
        onDismissRequest = { confirmCancel = 0 },
        title = { Text("Hủy đơn thuê?") },
        text = { Text("Bạn có chắc muốn hủy đơn #$confirmCancel? Chỉ đơn đang chờ xác nhận mới hủy được.") },
        confirmButton = { TextButton(onClick = {
            val id = confirmCancel; confirmCancel = 0
            scope.launch { try { ApiService.huyDon(id); notify("Đã hủy đơn #$id"); reload++ }
                catch(e: Exception) { notify(e.message.orEmpty()) } }
        }) { Text("Xác nhận hủy") } },
        dismissButton = { TextButton(onClick = { confirmCancel = 0 }) { Text("Giữ đơn") } }
    )
    Frame("Đơn thuê của tôi",onBack){
        StatusView(busy,error){reload++}
        if(!busy && error.isBlank() && orders.length()==0)Text("Chưa có đơn thuê nào.")
        for(i in 0 until orders.length()){
            val o=orders.getJSONObject(i);val id=o.optInt("OrderId")
            Card(colors=CardDefaults.cardColors(containerColor=Color.White),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                        Text("Đơn #$id",fontWeight=FontWeight.Bold,color=darkLeaf)
                        Text(statusVN(o.optString("Status")),color=leaf,fontWeight=FontWeight.Bold)
                    }
                    Text("Ngày đặt: ${dateText(o.optString("CreatedAt"))}",fontSize=12.sp,color=Color.Gray)
                    Text("Thuê ${o.optInt("RentalDays")} ngày")
                    Text("Tổng: ${money(o.optInt("RentalTotal")+o.optInt("DepositTotal")-o.optInt("DiscountAmount"))}",fontWeight=FontWeight.Medium)
                    Row {
                        TextButton(onClick={onDetails(id)}){
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Xem chi tiết")
                        }
                        if(o.optString("Status")=="PENDING")TextButton(onClick={confirmCancel = id}){
                            Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFAB3A33), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hủy đơn",color=Color(0xFFAB3A33))
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun OrderDetailsPage(id:Int,onBack:()->Unit,notify:(String)->Unit){
    var data by remember(id){mutableStateOf<JSONObject?>(null)};var error by remember{mutableStateOf("")}
    LaunchedEffect(id){try{data=ApiService.chiTietDon(id)}catch(e:Exception){error=e.message.orEmpty()}}
    Frame("Chi tiết đơn #$id",onBack){
        if(error.isNotBlank())Text(error,color=Color.Red)
        val order=data?.optJSONObject("order")
        if(order==null && error.isBlank())CircularProgressIndicator()
        if(order!=null){
            Text("Trạng thái: ${statusVN(order.optString("Status"))}",fontWeight=FontWeight.Bold,color=leaf)
            Text("Số ngày thuê: ${order.optInt("RentalDays")}")
            Text("Ngày nhận: ${dateText(order.optString("StartDate"))}")
            Text("Hạn trả: ${dateText(order.optString("DueDate"))}")
            Text("Tiền thuê: ${money(order.optInt("RentalTotal"))}")
            Text("Tiền cọc: ${money(order.optInt("DepositTotal"))}")
            Text("Giảm giá: ${money(order.optInt("DiscountAmount"))}")
            Text("Thanh toán: ${order.optString("PaymentMethod")}")
            Text("Ghi chú: ${order.optString("Note")}")
            HorizontalDivider()
            Text("Các cuốn sách",fontWeight=FontWeight.Bold)
            val items=data?.optJSONArray("items")?:JSONArray()
            for(i in 0 until items.length()){
                val b=items.getJSONObject(i)
                Row(verticalAlignment=Alignment.CenterVertically){
                    BookCover(b.optString("CoverUrl"),Modifier.size(55.dp,75.dp));Spacer(Modifier.width(12.dp))
                    Column {Text(b.optString("Title"),fontWeight=FontWeight.Bold);Text("SL: ${b.optInt("Quantity")} · ${money(b.optInt("UnitDailyPrice"))}/ngày")}
                }
            }
        }
    }
}

@Composable
fun NotificationsPage(onBack:()->Unit,notify:(String)->Unit){
    var reload by remember{mutableIntStateOf(0)};var items by remember{mutableStateOf(JSONArray())}
    var error by remember{mutableStateOf("")};val scope=rememberCoroutineScope()
    LaunchedEffect(reload){try{items=ApiService.thongBao();error=""}catch(e:Exception){error=e.message.orEmpty()}}
    Frame("Thông báo",onBack){
        if(error.isNotBlank())StatusView(false,error){reload++}
        if(items.length()==0)Text("Chưa có thông báo.")
        for(i in 0 until items.length()){
            val n=items.getJSONObject(i)
            Card(colors=CardDefaults.cardColors(containerColor=if(n.optBoolean("IsRead"))Color.White else Color(0xFFE1F1E8))){
                Row(Modifier.fillMaxWidth().clickable {
                    scope.launch{try{ApiService.daDoc(n.optInt("NotificationId"));reload++}catch(e:Exception){notify(e.message.orEmpty())}}
                }.padding(14.dp), verticalAlignment = Alignment.CenterVertically){
                    Icon(
                        imageVector = if (n.optBoolean("IsRead")) Icons.Default.NotificationsNone else Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = if (n.optBoolean("IsRead")) Color.Gray else leaf,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(n.optString("Title"),fontWeight=FontWeight.Bold)
                        Text(n.optString("Content"))
                        Text(dateText(n.optString("CreatedAt")),fontSize=12.sp,color=Color.Gray)
                    }
                }
            }
        }
    }
}
@Composable
fun SupportPage(onBack:()->Unit,notify:(String)->Unit){
    var reload by remember{mutableIntStateOf(0)};var tickets by remember{mutableStateOf(JSONArray())}
    var subject by remember{mutableStateOf("")};var content by remember{mutableStateOf("")}
    var error by remember{mutableStateOf("")};val scope=rememberCoroutineScope()
    LaunchedEffect(reload){try{tickets=ApiService.hoTro();error=""}catch(e:Exception){error=e.message.orEmpty()}}
    Frame("Hỗ trợ thư viện",onBack){
        Text("Gửi yêu cầu hỗ trợ",fontWeight=FontWeight.Bold,color=darkLeaf)
        OutlinedTextField(
            value=subject,
            onValueChange={subject=it.take(200)},
            label={Text("Tiêu đề")},
            leadingIcon = { Icon(Icons.Default.Title, contentDescription = null, tint = leaf) },
            modifier=Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value=content,
            onValueChange={content=it.take(2000)},
            label={Text("Nội dung cần hỗ trợ")},
            leadingIcon = { Icon(Icons.Default.Message, contentDescription = null, tint = leaf) },
            modifier=Modifier.fillMaxWidth(),
            minLines=3
        )
        Button(onClick={scope.launch{try{ApiService.guiHoTro(subject,content);subject="";content="";notify("Đã gửi yêu cầu hỗ trợ");reload++}catch(e:Exception){notify(e.message.orEmpty())}}},enabled=subject.isNotBlank()&&content.isNotBlank(),colors=ButtonDefaults.buttonColors(containerColor=leaf)){
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Gửi yêu cầu")
        }
        HorizontalDivider()
        Text("Lịch sử hỗ trợ",fontWeight=FontWeight.Bold)
        if(error.isNotBlank())Text(error,color=Color.Red)
        for(i in 0 until tickets.length()){
            val t=tickets.getJSONObject(i)
            Card(colors=CardDefaults.cardColors(containerColor=Color.White)){
                Column(Modifier.fillMaxWidth().padding(12.dp)){
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = leaf, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("#${t.optInt("TicketId")} · ${t.optString("Subject")}",fontWeight=FontWeight.Bold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(t.optString("Content"))
                    Spacer(Modifier.height(4.dp))
                    Text(t.optString("Status"),color=leaf,fontWeight=FontWeight.Medium,fontSize=12.sp)
                }
            }
        }
    }
}

data class CustomerUser(val id:String,val name:String,val email:String,val phone:String,val address:String,val role:String){
    companion object{
        fun fromJson(j:JSONObject)=CustomerUser(j.optString("userId"),j.optString("fullName"),j.optString("email"),j.optString("phone"),j.optString("address"),j.optString("role"))
    }
}
@Composable
fun ProfilePage(user:CustomerUser,onBack:()->Unit,onProfile:(CustomerUser)->Unit,onFavorites:()->Unit,onNotifications:()->Unit,onSupport:()->Unit,onLogout:()->Unit,notify:(String)->Unit){
    var name by remember(user.id){mutableStateOf(user.name)}
    var phone by remember(user.id){mutableStateOf(user.phone)}
    var address by remember(user.id){mutableStateOf(user.address)}
    var oldPassword by remember{mutableStateOf("")};var newPassword by remember{mutableStateOf("")}
    val scope=rememberCoroutineScope()
    Frame("Tài khoản của tôi",onBack){
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Badge, contentDescription = null, tint = leaf, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("Mã khách hàng: ${user.id}",fontWeight=FontWeight.Bold,color=leaf)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(user.email,color=Color.Gray)
        }
        OutlinedTextField(value=name,onValueChange={name=it},label={Text("Họ tên")},leadingIcon={Icon(Icons.Default.Person,contentDescription=null,tint=leaf)},modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=phone,onValueChange={phone=it},label={Text("Số điện thoại")},leadingIcon={Icon(Icons.Default.Phone,contentDescription=null,tint=leaf)},modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=address,onValueChange={address=it},label={Text("Địa chỉ")},leadingIcon={Icon(Icons.Default.Home,contentDescription=null,tint=leaf)},modifier=Modifier.fillMaxWidth())
        Button(onClick={scope.launch{try{onProfile(CustomerUser.fromJson(ApiService.capNhat(name,phone,address)));notify("Đã lưu thông tin")}
        catch(e:Exception){notify(e.message.orEmpty())}}},colors=ButtonDefaults.buttonColors(containerColor=leaf)){
            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Lưu thông tin")
        }
        HorizontalDivider()
        OutlinedButton(onClick=onFavorites,modifier=Modifier.fillMaxWidth()){
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sách yêu thích", color = darkLeaf)
        }
        OutlinedButton(onClick=onNotifications,modifier=Modifier.fillMaxWidth()){
            Icon(Icons.Default.Notifications, contentDescription = null, tint = leaf, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Thông báo", color = darkLeaf)
        }
        OutlinedButton(onClick=onSupport,modifier=Modifier.fillMaxWidth()){
            Icon(Icons.Default.SupportAgent, contentDescription = null, tint = leaf, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Liên hệ hỗ trợ", color = darkLeaf)
        }
        HorizontalDivider()
        Text("Đổi mật khẩu",fontWeight=FontWeight.Bold,color=darkLeaf)
        OutlinedTextField(value=oldPassword,onValueChange={oldPassword=it},label={Text("Mật khẩu cũ")},leadingIcon={Icon(Icons.Default.Lock,contentDescription=null,tint=leaf)},visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=newPassword,onValueChange={newPassword=it},label={Text("Mật khẩu mới (tối thiểu 8 ký tự)")},leadingIcon={Icon(Icons.Default.VpnKey,contentDescription=null,tint=leaf)},visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
        Button(onClick={scope.launch{try{ApiService.doiMatKhau(oldPassword,newPassword);oldPassword="";newPassword="";notify("Đổi mật khẩu thành công")}
        catch(e:Exception){notify(e.message.orEmpty())}}},enabled=oldPassword.isNotBlank()&&newPassword.length>=8){
            Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Đổi mật khẩu")
        }
        HorizontalDivider()
        OutlinedButton(onClick=onLogout,modifier=Modifier.fillMaxWidth()){
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color(0xFFB63E39), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Đăng xuất",color=Color(0xFFB63E39))
        }
    }
}
