package com.example.qwen3chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.qwen3chat.databinding.ItemMessageBinding

class ChatAdapter(
    private val messages: List<ChatMessage>
) : RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size

    class MessageViewHolder(
        private val binding: ItemMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: ChatMessage) {
            binding.textViewMessage.text = message.text
            
            if (message.isUser) {
                binding.textViewMessage.setBackgroundResource(R.drawable.bg_message_user)
                binding.textViewMessage.textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            } else {
                binding.textViewMessage.setBackgroundResource(R.drawable.bg_message_bot)
                binding.textViewMessage.textAlignment = View.TEXT_ALIGNMENT_TEXT_START
            }
        }
    }
}
