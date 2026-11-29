package be.ictools.smsgateway.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import be.ictools.smsgateway.SmsGatewayApp
import be.ictools.smsgateway.sms.DeviceSmsGateway
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsSentReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as SmsGatewayApp
        val messageId = intent.getLongExtra(DeviceSmsGateway.EXTRA_MESSAGE_ID, -1L)
        if (messageId < 0) return
        // Read before goAsync(): it detaches the result, getResultCode() then returns 0
        // (RESULT_CANCELED) and every SMS would be reported as failed.
        val resultCode = this.resultCode
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.appContainer.repository.onSmsSent(
                    messageId = messageId,
                    success = resultCode == android.app.Activity.RESULT_OK,
                    error = if (resultCode == android.app.Activity.RESULT_OK) null else "SMS send error code: $resultCode",
                )
            } catch (t: Throwable) {
                android.util.Log.e("SmsSentReceiver", "onSmsSent failed", t)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
