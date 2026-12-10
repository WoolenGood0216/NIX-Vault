package com.nixvault.autofill

import android.service.autofill.AutofillService
import android.service.autofill.FillRequest
import android.service.autofill.FillCallback
import android.service.autofill.SaveRequest
import android.os.CancellationSignal

/**
 * Safe starter scaffold. Does not provide credentials yet.
 * Production work required: encrypted backup import, Android Keystore,
 * BiometricPrompt, app/domain matching, and explicit Dataset picker.
 */
class NixAutofillService : AutofillService() {
    override fun onFillRequest(request: FillRequest, cancellationSignal: CancellationSignal, callback: FillCallback) {
        callback.onSuccess(null) // fail closed until secure credential flow is implemented
    }
    override fun onSaveRequest(request: SaveRequest, callback: android.service.autofill.SaveCallback) {
        callback.onSuccess()
    }
}