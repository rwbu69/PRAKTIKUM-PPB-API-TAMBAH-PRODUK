package com.example.k2_latihanapi

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.fragment.findNavController
import com.example.k2_latihanapi.api.ApiClient
import com.example.k2_latihanapi.databinding.FragmentAddProductBinding
import com.example.k2_latihanapi.model.ProductBody
import com.example.k2_latihanapi.product.ProductViewModel
import com.example.k2_latihanapi.session.SessionManager
import java.io.ByteArrayOutputStream
import java.io.InputStream


class AddProductFragment : Fragment() {

    private var _binding: FragmentAddProductBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProductViewModel
    private var imageBase64: String? = null

    private val selectImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                binding.imgProduct.setImageURI(it)
                imageBase64 = uriToBase64(it)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAddProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sessionManager = SessionManager(requireContext())
        val apiService = ApiClient.getApiService(sessionManager)
        viewModel = ProductViewModel(apiService)

        binding.btnSelectImage.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString()
            val desc = binding.etDesc.text.toString()
            val priceStr = binding.etPrice.text.toString()

            if (name.isNotEmpty() && priceStr.isNotEmpty() && imageBase64 != null) {
                val body = ProductBody(
                    name = name,
                    description = desc,
                    price = priceStr.toIntOrNull() ?: 0,
                    image = imageBase64!!
                )
                viewModel.addProduct(body)
            } else {

                Toast.makeText(requireContext(), "Semua data harus di isi", Toast.LENGTH_LONG)
                    .show()
            }
        }
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }
        viewModel.successMessage.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG)
                .show()
            findNavController().popBackStack()
        }
        viewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG)
                .show()
        }
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream: InputStream? = requireContext().contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val outputStream = ByteArrayOutputStream()

            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            val bytes = outputStream.toByteArray()
            val base64String = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val mimeType = requireContext().contentResolver.getType(uri) ?: "image/jpeg"
            "data:$mimeType;base64,$base64String"
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}