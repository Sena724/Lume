package com.univap.lume.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.univap.lume.R

class ActivityNovaSenha : AppCompatActivity() {

    private lateinit var edt_novaSenha: EditText
    private lateinit var edt_confirmarSenha: EditText
    private lateinit var btn_salvar: Button
    private lateinit var txt_avisos: TextView
    private lateinit var mAuth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var email: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_novasenha)

        email              = intent.getStringExtra("email") ?: ""
        edt_novaSenha      = findViewById(R.id.edt_novaSenha)
        edt_confirmarSenha = findViewById(R.id.edt_confirmarSenha)
        btn_salvar         = findViewById(R.id.btn_salvar)
        txt_avisos         = findViewById(R.id.txt_avisos)
        mAuth              = FirebaseAuth.getInstance()

        btn_salvar.setOnClickListener { alterarSenha() }
    }

    private fun alterarSenha() {
        val nova      = edt_novaSenha.text.toString()
        val confirmar = edt_confirmarSenha.text.toString()

        if (!validarSenha(nova, confirmar)) return

        btn_salvar.isEnabled = false
        txt_avisos.text = "Atualizando senha..."
        txt_avisos.setTextColor(getColor(android.R.color.darker_gray))

        val usuario = mAuth.currentUser

        if (usuario != null && usuario.email == email) {
            // Usuário ainda está logado: atualiza direto
            usuario.updatePassword(nova)
                .addOnSuccessListener { finalizarComSucesso() }
                .addOnFailureListener { e ->
                    // Sessão expirou: precisa reautenticar
                    if (e.message?.contains("requires-recent-login") == true) {
                        txt_avisos.text = "Sessão expirada. Fazendo login novamente..."
                        reautenticarEAtualizar(usuario.email ?: email, nova)
                    } else {
                        mostrarErro("Erro ao atualizar senha.")
                    }
                }
        } else {
            // Usuário não está logado: usa o link de reset do Firebase como fallback
            usarResetFirebase()
        }
    }

    // Caso a sessão tenha expirado, faz login com a senha antiga antes de trocar
    private fun reautenticarEAtualizar(emailUsuario: String, novaSenha: String) {
        // Solicita a senha atual ao usuário para reautenticar
        // Neste fluxo de recuperação, usamos o reset link do Firebase
        usarResetFirebase()
    }

    // Fallback seguro: envia link oficial do Firebase para redefinir
    private fun usarResetFirebase() {
        mAuth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                txt_avisos.text = "✅ Link de redefinição enviado para $email\nClique no link e volte para fazer login."
                txt_avisos.setTextColor(getColor(android.R.color.holo_green_dark))
                btn_salvar.isEnabled = false
                limparFirestore()

                txt_avisos.postDelayed({
                    irParaLogin()
                }, 3000)
            }
            .addOnFailureListener {
                mostrarErro("Erro ao enviar link. Tente novamente.")
            }
    }

    private fun finalizarComSucesso() {
        limparFirestore()
        txt_avisos.text = "✅ Senha alterada com sucesso!"
        txt_avisos.setTextColor(getColor(android.R.color.holo_green_dark))
        btn_salvar.isEnabled = false

        txt_avisos.postDelayed({ irParaLogin() }, 2000)
    }

    // Apaga o documento de recuperação do Firestore após uso
    private fun limparFirestore() {
        db.collection("recuperacao_senha").document(email).delete()
    }

    private fun irParaLogin() {
        val intent = Intent(this, ActivityLogin::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun validarSenha(nova: String, confirmar: String): Boolean {
        if (nova.length < 6) {
            edt_novaSenha.error = "Mínimo 6 caracteres"
            edt_novaSenha.requestFocus()
            return false
        }
        if (nova != confirmar) {
            edt_confirmarSenha.error = "As senhas não coincidem"
            edt_confirmarSenha.requestFocus()
            return false
        }
        return true
    }

    private fun mostrarErro(msg: String) {
        txt_avisos.text = "❌ $msg"
        txt_avisos.setTextColor(getColor(android.R.color.holo_red_dark))
        btn_salvar.isEnabled = true
    }
}