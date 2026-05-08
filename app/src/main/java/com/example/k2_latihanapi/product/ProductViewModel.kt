package com.example.k2_latihanapi.product

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.k2_latihanapi.api.ApiService
import com.example.k2_latihanapi.model.Product
import com.example.k2_latihanapi.model.ProductBody
import kotlinx.coroutines.launch

class ProductViewModel(private val apiService: ApiService) : ViewModel() {
    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _successMessage = MutableLiveData<String?>()
    val successMessage: LiveData<String?> = _successMessage

    fun getProductsFromAPI() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.getProducts()
                if (response.isSuccessful && response.body() != null) {
                    _products.value = response.body()?.data ?: emptyList()
                } else if (response.code() == 401) {
                    _errorMessage.value = "Sesi sudah habis, silahkan login kembali"
                } else {
                    _errorMessage.value = "Gagal mengambil data : ${response.code()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Gagal mengambil data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addProduct(body: ProductBody) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = apiService.createProduct(body)
                if (response.isSuccessful) {
                    _successMessage.value = "Produk berhasil ditambahkan"
                } else {
                    _errorMessage.value = "Gagal Menambah Produk"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error Koneksi : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

}