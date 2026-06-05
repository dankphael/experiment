package com.example.qwen3chat

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qwen3chat.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()
    
    private var qwenModel: QwenModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()
        loadQwenModel()
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(messages)
        binding.recyclerViewChat.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewChat.adapter = chatAdapter
    }

    private fun setupClickListeners() {
        binding.buttonSend.setOnClickListener {
            val message = binding.editTextInput.text.toString().trim()
            if (message.isNotEmpty()) {
                addMessage(message, isUser = true)
                binding.editTextInput.text?.clear()
                generateResponse(message)
            }
        }
    }

    private fun addMessage(text: String, isUser: Boolean) {
        messages.add(ChatMessage(text, isUser))
        chatAdapter.notifyItemInserted(messages.size - 1)
        binding.recyclerViewChat.scrollToPosition(messages.size - 1)
    }

    private fun loadQwenModel() {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    // Initialize the Qwen model from assets or external storage
                    qwenModel = QwenModel(applicationContext)
                }
                addMessage("Qwen3-4B loaded! How can I help you?", isUser = false)
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        "Failed to load model: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    addMessage("Error loading model. Please ensure the model files are in place.", isUser = false)
                }
            }
        }
    }

    private fun generateResponse(userMessage: String) {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            
            try {
                val response = withContext(Dispatchers.IO) {
                    qwenModel?.generate(userMessage) ?: "Model not loaded"
                }
                addMessage(response, isUser = false)
            } catch (e: Exception) {
                addMessage("Error generating response: ${e.message}", isUser = false)
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}
