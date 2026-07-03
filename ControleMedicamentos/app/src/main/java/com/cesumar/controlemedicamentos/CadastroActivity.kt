package com.cesumar.controlemedicamentos

import android.app.TimePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cesumar.controlemedicamentos.data.AppDatabase
import com.cesumar.controlemedicamentos.data.Horario
import com.cesumar.controlemedicamentos.data.HorarioDao
import com.cesumar.controlemedicamentos.data.Medicamento
import com.cesumar.controlemedicamentos.data.MedicamentoDao
import com.cesumar.controlemedicamentos.databinding.ActivityCadastroBinding
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Tela usada tanto para cadastrar um novo medicamento quanto para
 * editar um já existente. Se a Activity receber um EXTRA_MEDICAMENTO_ID,
 * ela entra em modo de edição e carrega os dados atuais no formulário.
 *
 * Um medicamento pode ter um ou mais horários de uso ao longo do dia
 * (ex: 08:00, 14:00 e 20:00); cada horário adicionado vira um item na
 * lista [recyclerHorarios] e pode ser removido antes de salvar.
 */
class CadastroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroBinding
    private lateinit var medicamentoDao: MedicamentoDao
    private lateinit var horarioDao: HorarioDao

    private var medicamentoEmEdicao: Medicamento? = null
    private var horariosExistentes: List<Horario> = emptyList()

    // Horários (texto HH:mm) adicionados no formulário, na ordem em que
    // o usuário os incluiu.
    private val horariosAdicionados = mutableListOf<String>()
    private lateinit var horarioChipAdapter: HorarioChipAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getInstance(applicationContext)
        medicamentoDao = database.medicamentoDao()
        horarioDao = database.horarioDao()

        configurarListaDeHorarios()

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoCancelar.setOnClickListener { finish() }
        binding.botaoAdicionarHorario.setOnClickListener { abrirSeletorDeHorario() }
        binding.botaoSalvar.setOnClickListener { salvarMedicamento() }

        val idRecebido = intent.getLongExtra(EXTRA_MEDICAMENTO_ID, -1L)
        if (idRecebido != -1L) {
            carregarMedicamentoParaEdicao(idRecebido)
        }
    }

    private fun configurarListaDeHorarios() {
        horarioChipAdapter = HorarioChipAdapter(horariosAdicionados) { posicao ->
            horariosAdicionados.removeAt(posicao)
            horarioChipAdapter.notifyItemRemoved(posicao)
            atualizarVisibilidadeListaHorarios()
        }
        binding.recyclerHorarios.layoutManager = LinearLayoutManager(this)
        binding.recyclerHorarios.adapter = horarioChipAdapter
        atualizarVisibilidadeListaHorarios()
    }

    private fun atualizarVisibilidadeListaHorarios() {
        binding.textNenhumHorario.visibility =
            if (horariosAdicionados.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun carregarMedicamentoParaEdicao(id: Long) {
        binding.textTituloTela.text = getString(R.string.titulo_edicao)
        lifecycleScope.launch {
            val medicamento = medicamentoDao.buscarPorId(id)
            medicamento?.let {
                medicamentoEmEdicao = it
                horariosExistentes = horarioDao.listarPorMedicamento(id)
                binding.editNome.setText(it.nome)
                binding.editDosagem.setText(it.dosagem)

                horariosAdicionados.clear()
                horariosAdicionados.addAll(horariosExistentes.map { horario -> horario.horario })
                horarioChipAdapter.notifyDataSetChanged()
                atualizarVisibilidadeListaHorarios()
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
                val horarioEscolhido = String.format("%02d:%02d", hora, minuto)
                if (!horariosAdicionados.contains(horarioEscolhido)) {
                    horariosAdicionados.add(horarioEscolhido)
                    horariosAdicionados.sort()
                    horarioChipAdapter.notifyDataSetChanged()
                    atualizarVisibilidadeListaHorarios()
                }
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
        if (horariosAdicionados.isEmpty()) {
            android.widget.Toast.makeText(this, R.string.erro_horario_vazio, android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val medicamentoExistente = medicamentoEmEdicao
        val horariosAntigos = horariosExistentes

        lifecycleScope.launch {
            val medicamentoId = if (medicamentoExistente != null) {
                medicamentoDao.atualizar(medicamentoExistente.copy(nome = nome, dosagem = dosagem))
                medicamentoExistente.id
            } else {
                medicamentoDao.inserir(Medicamento(nome = nome, dosagem = dosagem))
            }

            // Recria os horários do medicamento a partir da lista atual do
            // formulário, preservando o status "tomado" dos horários que
            // já existiam e continuam presentes (edição), e criando novos
            // registros (sem marcação) para os horários recém-adicionados.
            horarioDao.excluirPorMedicamento(medicamentoId)
            val novosHorarios = horariosAdicionados.map { horarioTexto ->
                val existente = horariosAntigos.find { it.horario == horarioTexto }
                Horario(
                    medicamentoId = medicamentoId,
                    horario = horarioTexto,
                    tomado = existente?.tomado ?: false,
                    dataUltimoTomado = existente?.dataUltimoTomado
                )
            }
            horarioDao.inserirTodos(novosHorarios)

            finish()
        }
    }

    companion object {
        const val EXTRA_MEDICAMENTO_ID = "extra_medicamento_id"
    }
}
