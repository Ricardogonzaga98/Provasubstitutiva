package com.cesumar.controlemedicamentos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cesumar.controlemedicamentos.data.Horario
import com.cesumar.controlemedicamentos.data.MedicamentoComHorarios
import com.cesumar.controlemedicamentos.databinding.ItemMedicamentoBinding

/**
 * Adapter responsável por exibir a lista de medicamentos na tela principal.
 *
 * Recebe callbacks (lambdas) da Activity para tratar os cliques de
 * marcar horário como tomado, editar e excluir, mantendo a lógica de
 * negócio fora do adapter (responsabilidade única).
 */
class MedicamentoAdapter(
    private val aoMarcarTomado: (Horario, Boolean) -> Unit,
    private val aoEditar: (MedicamentoComHorarios) -> Unit,
    private val aoExcluir: (MedicamentoComHorarios) -> Unit
) : ListAdapter<MedicamentoComHorarios, MedicamentoAdapter.MedicamentoViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicamentoViewHolder {
        val binding = ItemMedicamentoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MedicamentoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MedicamentoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MedicamentoViewHolder(
        private val binding: ItemMedicamentoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val horarioAdapter = HorarioAdapter(aoMarcarTomado)

        init {
            binding.recyclerHorarios.layoutManager = LinearLayoutManager(binding.root.context)
            binding.recyclerHorarios.adapter = horarioAdapter
        }

        fun bind(item: MedicamentoComHorarios) {
            binding.textNome.text = item.medicamento.nome
            binding.textDosagem.text = item.medicamento.dosagem
            horarioAdapter.submitList(item.horarios)

            binding.botaoEditar.setOnClickListener { aoEditar(item) }
            binding.botaoExcluir.setOnClickListener { aoExcluir(item) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MedicamentoComHorarios>() {
            override fun areItemsTheSame(oldItem: MedicamentoComHorarios, newItem: MedicamentoComHorarios) =
                oldItem.medicamento.id == newItem.medicamento.id

            override fun areContentsTheSame(oldItem: MedicamentoComHorarios, newItem: MedicamentoComHorarios) =
                oldItem == newItem
        }
    }
}
