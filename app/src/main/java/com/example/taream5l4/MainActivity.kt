package com.example.taream5l4

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnStartDownload: Button
    private lateinit var btnPauseDownload: Button
    private lateinit var btnStopDownload: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var progressCircular: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var tvFinalMessage: TextView
    private lateinit var imageResult: ImageView

    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var isPaused = false

    @Volatile
    private var isStopped = false

    @Volatile
    private var currentProgress = 0

    private var downloadThread: Thread? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnStartDownload = findViewById(R.id.btnStartDownload)
        btnPauseDownload = findViewById(R.id.btnPauseDownload)
        btnStopDownload = findViewById(R.id.btnStopDownload)
        progressBar = findViewById(R.id.progressBar)
        progressCircular = findViewById(R.id.progressCircular)
        tvProgress = findViewById(R.id.tvProgress)
        tvFinalMessage = findViewById(R.id.tvFinalMessage)
        imageResult = findViewById(R.id.imageResult)

        btnStartDownload.setOnClickListener {
            iniciarDescarga()
        }

        btnPauseDownload.setOnClickListener {
            pausarOReanudarDescarga()
        }

        btnStopDownload.setOnClickListener {
            detenerDescarga()
        }
    }

    private fun iniciarDescarga() {
        if (downloadThread != null && downloadThread!!.isAlive) return

        isPaused = false
        isStopped = false
        currentProgress = 0

        progressBar.progress = 0
        tvProgress.text = "Descargando: 0%"
        tvFinalMessage.text = ""
        imageResult.visibility = View.GONE
        progressCircular.visibility = View.VISIBLE

        btnPauseDownload.text = "Pause"
        btnStartDownload.isEnabled = false

        downloadThread = Thread {
            while (currentProgress < 100 && !isStopped) {
                if (!isPaused) {
                    Thread.sleep(500)
                    currentProgress += 5

                    handler.post {
                        progressBar.progress = currentProgress
                        tvProgress.text = "Descargando: $currentProgress%"
                    }
                } else {
                    Thread.sleep(200)
                }
            }

            handler.post {
                progressCircular.visibility = View.GONE
                btnStartDownload.isEnabled = true

                if (isStopped) {
                    progressBar.progress = 0
                    currentProgress = 0
                    tvProgress.text = "Descarga detenida"
                    tvFinalMessage.text = "La descarga fue cancelada"
                    imageResult.visibility = View.GONE
                } else if (currentProgress >= 100) {
                    tvProgress.text = "Descargando: 100%"
                    tvFinalMessage.text = "¡Descarga completada!"
                    imageResult.visibility = View.VISIBLE
                    imageResult.setImageResource(R.drawable.pantera_negra)
                }
            }
        }

        downloadThread?.start()
    }

    private fun pausarOReanudarDescarga() {
        if (downloadThread == null || !downloadThread!!.isAlive) return

        isPaused = !isPaused

        if (isPaused) {
            btnPauseDownload.text = "Resume"
            tvFinalMessage.text = "Descarga pausada"
        } else {
            btnPauseDownload.text = "Pause"
            tvFinalMessage.text = "Descarga reanudada"
        }
    }

    private fun detenerDescarga() {
        if (downloadThread == null || !downloadThread!!.isAlive) return

        isStopped = true
        isPaused = false
        btnPauseDownload.text = "Pause"
    }
}