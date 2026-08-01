package com.univap.lume.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.univap.lume.R
import com.univap.lume.databinding.ActivityParabensBinding

class ActivityParabens : AppCompatActivity() {

    companion object {
        const val EXTRA_UNIDADE_CONCLUIDA = "extra_unidade_concluida"
        const val TOTAL_UNIDADES = 5

        // AvatarActivity salva: "avatar12", "avatar22", ..., "avatar62"
        private val gifMap = mapOf(
            "avatar12" to R.drawable.pulo12,
            "avatar22" to R.drawable.pulo22,
            "avatar32" to R.drawable.pulo32,
            "avatar42" to R.drawable.pulo42,
            "avatar52" to R.drawable.pulo52,
            "avatar62" to R.drawable.pulo62
        )

        // Título de destaque, muda a cada unidade concluída
        private val tituloMap = mapOf(
            1 to "Primeiro passo! 🎉",
            2 to "Mandou bem! 🔥",
            3 to "Na metade! 🚀",
            4 to "Quase lá! ✨",
            5 to "Você conseguiu! 🏆"
        )

        // Subtítulo, muda a cada unidade concluída
        private val subtituloMap = mapOf(
            1 to "Você concluiu a Unidade 1!",
            2 to "Você concluiu a Unidade 2!",
            3 to "Você concluiu a Unidade 3!",
            4 to "Você concluiu a Unidade 4!",
            5 to "Você concluiu a última unidade!"
        )

        private val motivacaoMap = mapOf(
            1 to "Você deu o primeiro passo! Continue assim para dominar todos os sons do português!",
            2 to "Já são duas unidades! Você está construindo uma base incrível! 💪",
            3 to "Metade do caminho! Seu progresso é impressionante! 🚀",
            4 to "Quase lá! Só mais uma unidade para completar tudo! ✨",
            5 to "Você concluiu todas as unidades! Parabéns, você é incrível! 🏆"
        )
    }

    private lateinit var binding: ActivityParabensBinding

    private var unidadeConcluida = 1
    private var nomeAvatar = "avatar12"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityParabensBinding.inflate(layoutInflater)
        setContentView(binding.root)

        unidadeConcluida = intent.getIntExtra(EXTRA_UNIDADE_CONCLUIDA, 1)
            .coerceIn(1, TOTAL_UNIDADES)

        nomeAvatar = getSharedPreferences("LumeSettings", MODE_PRIVATE)
            .getString("AVATAR_KEY", "avatar12") ?: "avatar12"

        setupUI()
        setupListeners()
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    private fun setupUI() {
        binding.txtParabensTitulo.text = tituloMap[unidadeConcluida] ?: "Parabéns! 🎉"
        binding.txtParabensSubtitulo.text = subtituloMap[unidadeConcluida]
            ?: "Você concluiu a Unidade $unidadeConcluida!"

        carregarGifPersonagem()

        val porcentagem = (unidadeConcluida * 100) / TOTAL_UNIDADES
        binding.progressUnidades.progress = porcentagem
        binding.txtPorcentagem.text = "$porcentagem%"

        atualizarDotsUnidade()

        binding.txtMotivacional.text = motivacaoMap[unidadeConcluida] ?: "Continue se dedicando!"

        if (unidadeConcluida >= TOTAL_UNIDADES) {
            binding.btnProximaUnidade.visibility = View.GONE
        }
    }

    private fun carregarGifPersonagem() {
        val gifRes = gifMap[nomeAvatar] ?: R.drawable.pulo12

        Glide.with(this)
            .asGif()
            .load(gifRes)
            .into(binding.imgPersonagemGif)
    }

    private fun atualizarDotsUnidade() {
        val dots = listOf(
            binding.dotUnidade1,
            binding.dotUnidade2,
            binding.dotUnidade3,
            binding.dotUnidade4,
            binding.dotUnidade5
        )

        dots.forEachIndexed { index, dot ->
            val numero = index + 1
            when {
                numero < unidadeConcluida -> {
                    dot.text = "✓"
                    dot.setTextColor(android.graphics.Color.WHITE)
                    dot.setBackgroundResource(R.drawable.bg_dot_verde)
                }
                numero == unidadeConcluida -> {
                    dot.text = numero.toString()
                    dot.setTextColor(getColor(R.color.lume_verde))
                    dot.setBackgroundResource(R.drawable.bg_dot_verde_outline)
                }
                else -> {
                    dot.text = numero.toString()
                    dot.setTextColor(getColor(R.color.lume_texto))
                    dot.setBackgroundResource(R.drawable.bg_dot_cinza)
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Listeners
    // -------------------------------------------------------------------------

    private fun setupListeners() {
        binding.btnProximaUnidade.setOnClickListener {
            navegarParaProximaUnidade()
        }

        binding.btnRefazerUnidade.setOnClickListener {
            refazerUnidade()
        }

        binding.btnAboutParabens.setOnClickListener {
            startActivity(Intent(this, ActivityAboutLicoes::class.java))
        }

        binding.btnStopParabens.setOnClickListener {
            startActivity(
                Intent(this, ActivityStopLicoesAbout::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        }
    }

    private fun navegarParaProximaUnidade() {
        val proximaUnidade = unidadeConcluida + 1
        if (proximaUnidade > TOTAL_UNIDADES) return

        // Unidades sem tela de lições abrem direto no primeiro exercício
        val destino: Class<*>? = when (proximaUnidade) {
            2 -> ActivityU2EX1::class.java     // Unidade 2 começa direto no exercício
            3 -> ActivityLicoes3::class.java
            4 -> ActivityLicoes4::class.java
            5 -> ActivityLicoes5::class.java
            else -> null
        }

        destino?.let {
            startActivity(Intent(this, it))
            finish()
        }
    }

    private fun refazerUnidade() {
        val destino: Class<*>? = when (unidadeConcluida) {
            1 -> ActivityU1L1EX1::class.java
            2 -> ActivityU2EX1::class.java
            3 -> ActivityU3L3EX1::class.java
            4 -> ActivityLicoes4::class.java
            5 -> ActivityLicoes5::class.java
            else -> null
        }

        destino?.let {
            startActivity(Intent(this, it))
            finish()
        }
    }
}