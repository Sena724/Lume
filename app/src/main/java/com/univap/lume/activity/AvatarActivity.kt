package com.univap.lume.activity

import android.content.Intent
import android.os.Bundle
import com.univap.lume.model.MidiaLocalAvatar1
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.univap.lume.MainActivity
import com.google.android.material.imageview.ShapeableImageView
import com.univap.lume.R

class AvatarActivity : AppCompatActivity() {

    private lateinit var txt_mensagem2: TextView
    private lateinit var avatar1: ShapeableImageView
    private lateinit var avatar2: ShapeableImageView
    private lateinit var avatar3: ShapeableImageView
    private lateinit var avatar4: ShapeableImageView
    private lateinit var avatar5: ShapeableImageView
    private lateinit var avatar6: ShapeableImageView
    private lateinit var btn_confirmar_avatar: Button

    private var avatarSelecionado: String = ""
    private var usuarioIdRecebido: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_avatar)

        val sharedPreferences = getSharedPreferences("LumeSettings", MODE_PRIVATE)
        usuarioIdRecebido = sharedPreferences.getString("USER_ID_KEY", null)

        txt_mensagem2 = findViewById(R.id.txt_mensagem2)
        avatar1 = findViewById(R.id.avatar1)
        avatar2 = findViewById(R.id.avatar2)
        avatar3 = findViewById(R.id.avatar3)
        avatar4 = findViewById(R.id.avatar4)
        avatar5 = findViewById(R.id.avatar5)
        avatar6 = findViewById(R.id.avatar6)
        btn_confirmar_avatar = findViewById(R.id.btn_confirmar_avatar)

        avatar1.setOnClickListener { avatarSelecionado = "1" }
        avatar2.setOnClickListener { avatarSelecionado = "2" }
        avatar3.setOnClickListener { avatarSelecionado = "3" }
        avatar4.setOnClickListener { avatarSelecionado = "4" }
        avatar5.setOnClickListener { avatarSelecionado = "5" }
        avatar6.setOnClickListener { avatarSelecionado = "6" }

        btn_confirmar_avatar.setOnClickListener {
            if (avatarSelecionado.isNotEmpty()) {
                registraAvatar()
            } else {
                Toast.makeText(this, "Por favor, selecione um avatar primeiro!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun registraAvatar() {
        val id_user = usuarioIdRecebido ?: FirebaseAuth.getInstance().currentUser?.uid ?: ""

        // ex: "avatar12", "avatar22", ..., "avatar62"
        val nomeArquivoDrawable = "avatar${avatarSelecionado}2"

        if (id_user.isNotEmpty()) {
            val referencia = FirebaseDatabase.getInstance().getReference("midias_avatar")

            val novoAvatar = MidiaLocalAvatar1(
                id_usuario = id_user,
                id_midiaavatar = id_user,
                nome_res_avatar = nomeArquivoDrawable,
                titulo = "Avatar do Usuário"
            )

            referencia.child(id_user).setValue(novoAvatar).addOnSuccessListener {

                // ✅ Salva o nome do avatar localmente para a ActivityParabens usar
                // sem precisar buscar no Firebase a cada vez
                getSharedPreferences("LumeSettings", MODE_PRIVATE)
                    .edit()
                    .putString("AVATAR_KEY", nomeArquivoDrawable)
                    .apply()

                Toast.makeText(this, "Avatar salvo com sucesso!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()

            }.addOnFailureListener {
                Toast.makeText(this, "Erro ao salvar no banco", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Erro: Usuário não identificado", Toast.LENGTH_SHORT).show()
        }
    }
}