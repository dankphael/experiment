package com.example.qwen3chat

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qwen3chat.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
        initializeModel()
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

    private fun initializeModel() {
        val model = QwenModel(applicationContext)
        qwenModel = model

        if (model.isModelDownloaded()) {
            lifecycleScope.launch {
                withContext(Dispatchers.IO) { model.loadModel() }
                addMessage("Qwen3-4B loaded! How can I help you?", isUser = false)
            }
        } else {
            downloadModel(model)
        }
    }

    private fun downloadModel(model: QwenModel) {
        binding.downloadContainer.visibility = View.VISIBLE
        binding.cardInput.visibility = View.GONE
        binding.downloadProgressBar.isIndeterminate = true
        binding.downloadStatusText.text = "Starting download..."

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    model.downloadModel { bytesDownloaded, totalBytes ->
                        launch(Dispatchers.Main) {
                            if (totalBytes > 0) {
                                val progress = ((bytesDownloaded * 100) / totalBytes).toInt()
                                binding.downloadProgressBar.isIndeterminate = false
                                binding.downloadProgressBar.progress = progress
                                val downloadedMB = bytesDownloaded / (1024 * 1024)
                                val totalMB = totalBytes / (1024 * 1024)
                                binding.downloadStatusText.text =
                                    "Downloading model... ${downloadedMB}MB / ${totalMB}MB ($progress%)"
                            } else {
                                val downloadedMB = bytesDownloaded / (1024 * 1024)
                                binding.downloadStatusText.text =
                                    "Downloading model... ${downloadedMB}MB"
                            }
                        }
                    }
                    model.loadModel()
                }

                binding.downloadContainer.visibility = View.GONE
                binding.cardInput.visibility = View.VISIBLE
                addMessage("Qwen3-4B downloaded and loaded! How can I help you?", isUser = false)
            } catch (e: Exception) {
                binding.downloadContainer.visibility = View.GONE
                binding.cardInput.visibility = View.VISIBLE
                Toast.makeText(
                    this@MainActivity,
                    "Download failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                addMessage(
                    "Failed to download model: ${e.message}\nPlease check your internet connection and restart the app.",
                    isUser = false
                )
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
