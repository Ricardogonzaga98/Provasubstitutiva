package com.cesumar.controlemedicamentos

import android.app.TimePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.cesumar.controlemedicamentos.data.AppDatabase
import com.cesumar.controlemedicamentos.data.Medicamento
import com.cesumar.controlemedicamentos.data.MedicamentoDao
import com.cesumar.controlemedicamentos.databinding.ActivityCadastroBinding
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Tela usada tanto para cadastrar um novo medicamento quanto para
 * editar um já existente. Se a Activity receber um EXTRA_MEDICAMENTO_ID,
 * ela entra em modo de edição e carrega os dados atuais no formulário.
 */
class CadastroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroBinding
    private lateinit var dao: MedicamentoDao

    private var medicamentoEmEdicao: Medicamento? = null
    private var horarioSelecionado: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dao = AppDatabase.getInstance(applicationContext).medicamentoDao()

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoCancelar.setOnClickListener { finish() }
        binding.botaoEscolherHorario.setOnClickListener { abrirSeletorDeHorario() }
        binding.botaoSalvar.setOnClickListener { salvarMedicamento() }

        val idRecebido = intent.getLongExtra(EXTRA_MEDICAMENTO_ID, -1L)
        if (idRecebido != -1L) {
            carregarMedicamentoParaEdicao(idRecebido)
        }
    }

    private fun carregarMedicamentoParaEdicao(id: Long) {
        binding.textTituloTela.text = getString(R.string.titulo_edicao)
        lifecycleScope.launch {
            val medicamento = dao.buscarPorId(id)
            medicamento?.let {
                medicamentoEmEdicao = it
                horarioSelecionado = it.horario
                binding.editNome.setText(it.nome)
                binding.editDosagem.setText(it.dosagem)
                binding.botaoEscolherHorario.text = it.horario
            }
        }
    }

    private fun abrirSeletorDeHorario() {
        val calendar = Calendar.getInstance()
        val horaAtual = calendar.get(Calendar.HOUR_OF_DAY)
        val minutoAtual = calendar.get(Calendar.MINUTE)

        // is24HourView = true para manter a leitura simples (formato comum no Brasil)
        TimePickerDialog(
            this,
            { _, hora, minuto ->
                horarioSelecionado = String.format("%02d:%02d", hora, minuto)
                binding.botaoEscolherHorario.text = horarioSelecionado
            },
            horaAtual,
            minutoAtual,
            true
        ).show()
    }

    private fun salvarMedicamento() {
        val nome = binding.editNome.text.toString().trim()
        val dosagem = binding.editDosagem.text.toString().trim()

        if (nome.isEmpty()) {
            binding.editNome.error = getString(R.string.erro_nome_vazio)
            return
        }
        if (dosagem.isEmpty()) {
            binding.editDosagem.error = getString(R.string.erro_dosagem_vazia)
            return
        }
        if (horarioSelecionado.isNullOrEmpty()) {
            android.widget.Toast.makeText(this, R.string.erro_horario_vazio, android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val medicamentoExistente = medicamentoEmEdicao

        lifecycleScope.launch {
            if (medicamentoExistente != null) {
                dao.atualizar(
                    medicamentoExistente.copy(
                        nome = nome,
                        dosagem = dosagem,
                        horario = horarioSelecionado!!
                    )
                )
            } else {
                dao.inserir(
                    Medicamento(
                        nome = nome,
                        dosagem = dosagem,
                        horario = horarioSelecionado!!
                    )
                )
            }
            finish()
        }
    }

    companion object {
        const val EXTRA_MEDICAMENTO_ID = "extra_medicamento_id"
    }
}
