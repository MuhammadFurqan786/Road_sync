package com.roadsync.home.presentation.notification

import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.roadsync.home.models.NotificationDataModel
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okhttp3.Callback
import okhttp3.Call
import java.io.IOException
import android.util.Log
import okhttp3.MediaType


object NotificationRepository {

    private val database = FirebaseDatabase.getInstance().reference

    fun sendNotification(userId: String, notification: NotificationDataModel) {
        val notificationId = database.child("notifications").child(userId).push().key ?: return
        database.child("notifications").child(userId).child(notificationId)
            .setValue(notification.copy(notificationId = notificationId))
            .addOnSuccessListener {
                // ✅ Call push server after DB write
                sendPushToServer(userId, notification.title, notification.body, notification.tripId ?: "")
            }
    }

    private fun sendPushToServer(userId: String, title: String, body: String, tripId: String) {
        // Example using OkHttp
        val client = OkHttpClient()
        val json = """
        {
            "userId": "$userId",
            "title": "$title",
            "body": "$body",
            "tripId": "$tripId"
        }
    """.trimIndent()

        val request = Request.Builder()
            .url("http://10.0.2.2:3000/sendNotification") // 👈 Emulator: use 10.0.2.2 for localhost
            .post(RequestBody.create(MediaType.get("application/json"), json))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("PushServer", "Failed: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                Log.d("PushServer", "Success: ${response.code()}")
            }
        })
    }

    fun getAllNotifications(userId: String, onNotificationsFetched: (List<NotificationDataModel>) -> Unit) {
        val ref = database.child("notifications").child(userId)
        ref.get().addOnSuccessListener { snapshot ->
            val notifications = snapshot.children.mapNotNull { it.getValue(NotificationDataModel::class.java) }
            onNotificationsFetched(notifications)
        }
    }


    fun listenForNotifications(userId: String, onNewNotification: (NotificationDataModel) -> Unit) {
        val ref = database.child("notifications").child(userId)
        ref.addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                snapshot.getValue(NotificationDataModel::class.java)?.let {
                    onNewNotification(it)
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
