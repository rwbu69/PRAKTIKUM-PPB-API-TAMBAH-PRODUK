package com.example.k2_latihanapi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.k2_latihanapi.api.ApiClient
import com.example.k2_latihanapi.auth.AuthViewModel
import com.example.k2_latihanapi.databinding.ActivityLoginBinding
import com.example.k2_latihanapi.session.SessionManager

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: AuthViewModel
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)){
//            v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }

        sessionManager = SessionManager(this)
        val apiService = ApiClient.getApiService(sessionManager)
        viewModel = AuthViewModel(apiService, sessionManager)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            viewModel.login(email, password)
        }
        
        viewModel.loginSuccess.observe(this){ isSuccess ->
            if (isSuccess){
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
        viewModel.isLoading.observe(this){ isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = !isLoading
        }
        viewModel.message.observe(this){ message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }
}