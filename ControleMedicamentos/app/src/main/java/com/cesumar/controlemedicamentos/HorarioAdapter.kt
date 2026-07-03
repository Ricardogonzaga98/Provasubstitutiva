package com.cesumar.controlemedicamentos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cesumar.controlemedicamentos.data.Horario
import com.cesumar.controlemedicamentos.databinding.ItemHorarioStatusBinding

/**
 * Exibe, dentro do card de um medicamento, cada horário de uso com seu
 * próprio checkbox de "já tomei" e status (tomado / pendente).
 */
class HorarioAdapter(
    private val aoMarcarTomado: (Horario, Boolean) -> Unit
) : ListAdapter<Horario, HorarioAdapter.HorarioViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HorarioViewHolder {
        val binding = ItemHorarioStatusBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HorarioViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HorarioViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HorarioViewHolder(
        private val binding: ItemHorarioStatusBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(horario: Horario) {
            binding.textHorario.text = horario.horario

            binding.checkTomado.setOnCheckedChangeListener(null)
            binding.checkTomado.isChecked = horario.tomado

            if (horario.tomado) {
                binding.textStatus.text = binding.root.context.getString(
                    R.string.status_tomado, horario.horario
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
                aoMarcarTomado(horario, marcado)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Horario>() {
            override fun areItemsTheSame(oldItem: Horario, newItem: Horario) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Horario, newItem: Horario) =
                oldItem == newItem
        }
    }
}
