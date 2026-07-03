package com.cesumar.controlemedicamentos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cesumar.controlemedicamentos.data.AppDatabase
import com.cesumar.controlemedicamentos.data.Horario
import com.cesumar.controlemedicamentos.data.HorarioDao
import com.cesumar.controlemedicamentos.data.MedicamentoComHorarios
import com.cesumar.controlemedicamentos.data.MedicamentoDao
import com.cesumar.controlemedicamentos.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Tela inicial do aplicativo: exibe a lista de medicamentos cadastrados,
 * permite marcar cada horário como "tomado", editar, excluir e navegar
 * para o cadastro de um novo medicamento.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var medicamentoDao: MedicamentoDao
    private lateinit var horarioDao: HorarioDao
    private lateinit var adapter: MedicamentoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getInstance(applicationContext)
        medicamentoDao = database.medicamentoDao()
        horarioDao = database.horarioDao()

        configurarLista()
        configurarBotaoAdicionar()
        observarMedicamentos()
    }

    private fun configurarLista() {
        adapter = MedicamentoAdapter(
            aoMarcarTomado = { horario, marcado -> marcarComoTomado(horario, marcado) },
            aoEditar = { item -> abrirEdicao(item) },
            aoExcluir = { item -> confirmarExclusao(item) }
        )
        binding.recyclerMedicamentos.layoutManager = LinearLayoutManager(this)
        binding.recyclerMedicamentos.adapter = adapter
    }

    private fun configurarBotaoAdicionar() {
        binding.fabAdicionar.setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java))
        }
    }

    /**
     * Observa continuamente a lista de medicamentos no banco de dados.
     * Como usamos Flow, a lista na tela é atualizada automaticamente
     * sempre que um item é inserido, editado ou removido.
     */
    private fun observarMedicamentos() {
        lifecycleScope.launch {
            medicamentoDao.listarComHorarios().collectLatest { lista ->
                val listaAtualizada = reiniciarStatusSeNovoDia(lista)
                adapter.submitList(listaAtualizada)
                binding.textListaVazia.visibility =
                    if (listaAtualizada.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                binding.recyclerMedicamentos.visibility =
                    if (listaAtualizada.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
            }
        }
    }

    /**
     * Caso algum horário tenha sido marcado como "tomado" em um dia anterior,
     * reiniciamos o status para que o usuário possa marcá-lo novamente hoje.
     */
    private fun reiniciarStatusSeNovoDia(lista: List<MedicamentoComHorarios>): List<MedicamentoComHorarios> {
        val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
        return lista.map { item ->
            val horariosCorrigidos = item.horarios.map { horario ->
                if (horario.tomado && horario.dataUltimoTomado != hoje) {
                    val corrigido = horario.copy(tomado = false, dataUltimoTomado = null)
                    lifecycleScope.launch { horarioDao.atualizar(corrigido) }
                    corrigido
                } else {
                    horario
                }
            }
            item.copy(horarios = horariosCorrigidos)
        }
    }

    private fun marcarComoTomado(horario: Horario, marcado: Boolean) {
        val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
        val atualizado = horario.copy(
            tomado = marcado,
            dataUltimoTomado = if (marcado) hoje else null
        )
        lifecycleScope.launch { horarioDao.atualizar(atualizado) }
    }

    private fun abrirEdicao(item: MedicamentoComHorarios) {
        val intent = Intent(this, CadastroActivity::class.java)
        intent.putExtra(CadastroActivity.EXTRA_MEDICAMENTO_ID, item.medicamento.id)
        startActivity(intent)
    }

    private fun confirmarExclusao(item: MedicamentoComHorarios) {
        AlertDialog.Builder(this)
            .setTitle(R.string.confirmar_exclusao_titulo)
            .setMessage(getString(R.string.confirmar_exclusao_mensagem, item.medicamento.nome))
            .setPositiveButton(R.string.sim) { _, _ ->
                lifecycleScope.launch { medicamentoDao.excluir(item.medicamento) }
            }
            .setNegativeButton(R.string.nao, null)
            .show()
    }
}
