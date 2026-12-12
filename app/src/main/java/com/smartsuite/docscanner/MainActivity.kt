package com.smartsuite.docscanner

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult

class MainActivity : ComponentActivity() {
    private lateinit var status: TextView

    private val scannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            val pdfUri = scanResult?.pdf?.uri
            if (pdfUri != null) {
                status.text = "Scan complete. Your PDF is ready to share."
                sharePdf(pdfUri)
            } else {
                status.text = "Scan completed, but no PDF was returned."
            }
        } else if (result.resultCode == RESULT_CANCELED) {
            status.text = "Scanning cancelled."
        } else {
            status.text = "Unable to complete scan. Please try again."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val padding = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
        }

        val title = TextView(this).apply {
            text = "Smart Document Scanner"
            textSize = 25f
            setPadding(0, 0, 0, padding / 2)
        }

        val intro = TextView(this).apply {
            text = "Scan paper documents, crop pages and create PDF files."
            textSize = 16f
            setPadding(0, 0, 0, padding)
        }

        val scanButton = Button(this).apply {
            text = "Scan document"
            setOnClickListener { startScan() }
        }

        status = TextView(this).apply {
            text = "Your scanned documents stay on your device unless you choose to share them."
            textSize = 14f
            setPadding(0, padding, 0, 0)
        }

        layout.addView(title)
        layout.addView(intro)
        layout.addView(scanButton)
        layout.addView(status)
        setContentView(layout)
    }

    private fun startScan() {
        status.text = "Opening document scanner…"
        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(20)
            .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF)
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()

        val scanner = GmsDocumentScanning.getClient(options)
        scanner.getStartScanIntent(this)
            .addOnSuccessListener { intentSender ->
                scannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
            }
            .addOnFailureListener {
                status.text = "Scanner unavailable. Check Google Play services and try again."
                Toast.makeText(this, "Could not start scanner", Toast.LENGTH_LONG).show()
            }
    }

    private fun sharePdf(uri: Uri) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, "Share scanned PDF"))
    }
}
