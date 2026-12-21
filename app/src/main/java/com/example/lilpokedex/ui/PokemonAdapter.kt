package com.example.lilpokedex.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.lilpokedex.R
import com.example.lilpokedex.data.api.PokeApiClient
import com.example.lilpokedex.data.model.PokemonPreview
import com.example.lilpokedex.databinding.ItemPokemonBinding

class PokemonAdapter(
    private val onPokemonClick: (PokemonPreview) -> Unit,
) : ListAdapter<PokemonPreview, PokemonAdapter.PokemonViewHolder>(PokemonDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val binding = ItemPokemonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PokemonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PokemonViewHolder(
        private val binding: ItemPokemonBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(pokemon: PokemonPreview) {
            binding.pokemonNumber.text = formatPokemonNumber(pokemon.id)
            binding.pokemonName.text = formatPokemonName(pokemon.name)
            binding.pokemonImage.load(PokeApiClient.artworkUrl(pokemon.id)) {
                crossfade(true)
                placeholder(R.drawable.ic_pokeball)
                error(R.drawable.ic_pokeball)
            }
            binding.root.setOnClickListener { onPokemonClick(pokemon) }
        }
    }

    private object PokemonDiffCallback : DiffUtil.ItemCallback<PokemonPreview>() {
        override fun areItemsTheSame(oldItem: PokemonPreview, newItem: PokemonPreview): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: PokemonPreview, newItem: PokemonPreview): Boolean =
            oldItem == newItem
    }
}
