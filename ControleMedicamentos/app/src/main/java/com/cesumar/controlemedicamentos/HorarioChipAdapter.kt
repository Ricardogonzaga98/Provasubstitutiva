package com.cesumar.controlemedicamentos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cesumar.controlemedicamentos.databinding.ItemHorarioChipBinding

/**
 * Lista, na tela de cadastro/edição, os horários já adicionados pelo
 * usuário para o medicamento, permitindo remover algum antes de salvar.
 */
class HorarioChipAdapter(
    private val horarios: MutableList<String>,
    private val aoRemover: (Int) -> Unit
) : RecyclerView.Adapter<HorarioChipAdapter.ChipViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChipViewHolder {
        val binding = ItemHorarioChipBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ChipViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChipViewHolder, position: Int) {
        holder.bind(horarios[position])
    }

    override fun getItemCount(): Int = horarios.size

    inner class ChipViewHolder(
        private val binding: ItemHorarioChipBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(horario: String) {
            binding.textHorarioChip.text = horario
            binding.botaoRemoverHorario.setOnClickListener {
                aoRemover(bindingAdapterPosition)
            }
        }
    }
}
