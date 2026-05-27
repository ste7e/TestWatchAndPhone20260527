package com.example.testwatchandphone20260527.presentation

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.testwatchandphone20260527.R
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

    private val TAG = "WearMainActivity"
    private lateinit var counterDisplay: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        counterDisplay = findViewById(R.id.counterTextView)
        val sendToPhoneButton: Button = findViewById(R.id.sendToPhoneButton)

        // Listen for data changes from the phone
        Wearable.getDataClient(this).addListener { dataEvents ->
            dataEvents.forEach { event ->
                if (event.type == com.google.android.gms.wearable.DataEvent.TYPE_CHANGED) {
                    val dataItem = event.dataItem
                    if (dataItem.uri.path == "/counter_path") {
                        val dataMap = DataMapItem.fromDataItem(dataItem).dataMap
                        val count = dataMap.getInt("count_key", 0)
                        val timestamp = dataMap.getLong("timestamp", 0L)
                        Log.d(TAG, "Received count: $count at $timestamp")
                        counterDisplay.text = "Count from Phone: $count"
                    }
                }
            }
        }

        sendToPhoneButton.setOnClickListener {
            sendMessageToPhone("Hello from Wear OS!")
        }
    }

    private fun sendMessageToPhone(message: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val putDataMapRequest = PutDataMapRequest.create("/message_from_watch")
                putDataMapRequest.dataMap.putString("message", message)
                putDataMapRequest.dataMap.putLong("timestamp", System.currentTimeMillis())

                val request = putDataMapRequest.asPutDataRequest()
                request.setUrgent()

                val dataItem = Wearable.getDataClient(this@MainActivity).putDataItem(request).await()
                Log.d(TAG, "Message sent to phone: ${dataItem.uri}")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send message to phone: $e")
            }
        }
    }
}
