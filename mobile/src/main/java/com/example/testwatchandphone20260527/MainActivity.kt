package com.example.testwatchandphone20260527

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

    private val TAG = "PhoneMainActivity"
    private var counter = 0
    private lateinit var counterTextView: TextView
    private lateinit var messageFromWatchTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Assuming you use XML layout for phone

        counterTextView = findViewById(R.id.counterTextView)
        messageFromWatchTextView = findViewById(R.id.messageFromWatchTextView)
        val sendButton: Button = findViewById(R.id.sendToWatchButton)

        sendButton.setOnClickListener {
            counter++
            counterTextView.text = "Counter: $counter"
            sendDataToWearable(counter)
        }

        // Initialize DataClient listener
        Wearable.getDataClient(this).addListener { dataEvents ->
            dataEvents.forEach { event ->
                if (event.type == com.google.android.gms.wearable.DataEvent.TYPE_CHANGED) {
                    val dataItem = event.dataItem
                    if (dataItem.uri.path == "/message_from_watch") {
                        val dataMap = DataMapItem.fromDataItem(dataItem).dataMap
                        val message = dataMap.getString("message", "No message")
                        val timestamp = dataMap.getLong("timestamp", 0L)
                        Log.d(TAG, "Received message from watch: $message at $timestamp")
                        messageFromWatchTextView.text = "From Watch: $message (at $timestamp)"
                    }
                }
            }
        }
    }

    private fun sendDataToWearable(count: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val putDataMapRequest = PutDataMapRequest.create("/counter_path")
                putDataMapRequest.dataMap.putInt("count_key", count)
                putDataMapRequest.dataMap.putLong("timestamp", System.currentTimeMillis())

                val request = putDataMapRequest.asPutDataRequest()
                request.setUrgent() // Ensures prompt delivery

                val dataItem = Wearable.getDataClient(this@MainActivity).putDataItem(request).await()
                Log.d(TAG, "Data sent to wearable: ${dataItem.uri}")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send data to wearable: $e")
            }
        }
    }
}
