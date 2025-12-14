package com.example.yungman22_2_v5


import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.yungman22_2_v5.databinding.ActivityMainBinding
import com.example.yungman22_2_v5.utils.SharedPrefs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Если уже авторизован — переходим дальше
        if (SharedPrefs.hasSavedCredentials(this)) {
            goToNextScreen()
            return
        }

        binding.btnLogin.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            var hasError = false

            if (name.isEmpty()) {
                binding.tilName.error = "Имя обязательно"
                hasError = true
            } else {
                binding.tilName.error = null
            }

            if (password.isEmpty()) {
                binding.tilPassword.error = "Пароль обязателен"
                hasError = true
            } else {
                binding.tilPassword.error = null
            }

            if (!hasError) {
                SharedPrefs.saveCredentials(this, name, password)
                Toast.makeText(this, "Привет, $name!", Toast.LENGTH_SHORT).show()
                goToNextScreen()
            }
        }
    }

    private fun goToNextScreen() {
        val intent = Intent(this, RatesActivity::class.java)
        startActivity(intent)
        finish()
    }
}