package com.example.myapplication.ui.auth

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myapplication.R

class LoginFragment : Fragment(R.layout.fragment_login) {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        emailInput = view.findViewById(R.id.etEmail)
        passwordInput = view.findViewById(R.id.etPassword)
        loginButton = view.findViewById(R.id.btnLogin)

        val vkButton = view.findViewById<View>(R.id.btnVk)
        val okButton = view.findViewById<View>(R.id.btnOk)
        val register = view.findViewById<TextView>(R.id.tvRegister)
        val forgotPassword = view.findViewById<TextView>(R.id.tvForgotPassword)

        emailInput.doAfterTextChanged { validateInputs() }
        passwordInput.doAfterTextChanged { validateInputs() }

        loginButton.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
        }

        register.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        forgotPassword.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_resetPasswordFragment)
        }

        vkButton.setOnClickListener { openExternal("https://vk.com/") }
        okButton.setOnClickListener { openExternal("https://ok.ru/") }

        validateInputs()
    }

    private fun validateInputs() {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()
        loginButton.isEnabled = isValidEmail(email) && password.isNotEmpty()
    }

    private fun isValidEmail(value: String): Boolean {
        val noCyrillic = value.matches(Regex("^[a-zA-Z0-9@._+-]+$"))
        val validMask = android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()
        return noCyrillic && validMask
    }

    private fun openExternal(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
