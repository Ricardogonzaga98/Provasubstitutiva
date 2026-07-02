package com.cesumar.controlemedicamentos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cesumar.controlemedicamentos.data.Medicamento
import com.cesumar.controlemedicamentos.databinding.ItemMedicamentoBinding

/**
 * Adapter responsável por exibir a lista de medicamentos na tela principal.
 *
 * Recebe callbacks (lambdas) da Activity para tratar os cliques de
 * marcar como tomado, editar e excluir, mantendo a lógica de negócio
 * fora do adapter (responsabilidade única).
 */
class MedicamentoAdapter(
    private val aoMarcarTomado: (Medicamento, Boolean) -> Unit,
    private val aoEditar: (Medicamento) -> Unit,
    private val aoExcluir: (Medicamento) -> Unit
) : ListAdapter<Medicamento, MedicamentoAdapter.MedicamentoViewHolder>(DIFF_CALLBACK) {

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

        fun bind(medicamento: Medicamento) {
            binding.textNome.text = medicamento.nome
            binding.textDosagem.text = medicamento.dosagem
            binding.textHorario.text = medicamento.horario

            // Evita disparar o listener enquanto apenas atualizamos o estado visual
            binding.checkTomado.setOnCheckedChangeListener(null)
            binding.checkTomado.isChecked = medicamento.tomado

            if (medicamento.tomado) {
                binding.textStatus.text = binding.root.context.getString(
                    R.string.status_tomado, medicamento.horario
                )
                binding.textStatus.setTextColor(
                    binding.root.context.getColor(R.color.verde_tomado)
                )
            } else {
                binding.textStatus.text = binding.root.context.getString(R.string.status_pendente)
                binding.textStatus.setTextColor(
                    binding.root.context.getColor(R.color.laranja_alerta)
                )
            }

            binding.checkTomado.setOnCheckedChangeListener { _, marcado ->
                aoMarcarTomado(medicamento, marcado)
            }

            binding.botaoEditar.setOnClickListener { aoEditar(medicamento) }
            binding.botaoExcluir.setOnClickListener { aoExcluir(medicamento) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Medicamento>() {
            override fun areItemsTheSame(oldItem: Medicamento, newItem: Medicamento) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Medicamento, newItem: Medicamento) =
                oldItem == newItem
        }
    }
}
