package com.example.k2_latihanapi

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.k2_latihanapi.api.ApiClient
import com.example.k2_latihanapi.databinding.FragmentProductBinding
import com.example.k2_latihanapi.product.ProductAdapter
import com.example.k2_latihanapi.product.ProductViewModel
import com.example.k2_latihanapi.session.SessionManager

class ProductFragment : Fragment() {

    private var _binding : FragmentProductBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProductViewModel
    private lateinit var adapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)
        val sessionManager = SessionManager(requireContext())
        val apiService = ApiClient.getApiService(sessionManager)
        viewModel = ProductViewModel(apiService)

        binding.rvProducts.layoutManager = LinearLayoutManager(requireContext())
        viewModel.getProductsFromAPI()

        viewModel.products.observe(viewLifecycleOwner) { productList ->
            adapter = ProductAdapter(productList)
            binding.rvProducts.adapter = adapter
        }
        viewModel.isLoading.observe(viewLifecycleOwner){isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        binding.fabAddProduct.setOnClickListener {
            findNavController().navigate(R.id.action_productFragment_to_addProductFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}