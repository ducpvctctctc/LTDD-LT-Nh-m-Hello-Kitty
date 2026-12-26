package com.thuvienlasach.khachhang.models
data class Sach(
    val bookId: Int,
    val tenSach: String,
    val tacGia: String,
    val theLoai: String,
    val moTa: String,
    val giaThue: Int,
    val tienCoc: Int,
    val soLuongCon: Int,
    val anhBia: String?
)
