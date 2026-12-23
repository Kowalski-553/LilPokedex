package com.example.lilpokedex.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.lilpokedex.R
import com.example.lilpokedex.data.api.PokeApiClient
import com.example.lilpokedex.data.model.PokemonPreview
import com.example.lilpokedex.databinding.ItemPokemonBinding
import com.example.lilpokedex.ui.design.TypeColors
import com.example.lilpokedex.ui.design.applyArtworkRing

data class PokemonCardItem(
    val pokemon: PokemonPreview,
    val isFavorite: Boolean,
    val primaryType: String? = null,
)

class PokemonAdapter(
    private val onPokemonClick: (PokemonPreview) -> Unit,
    private val onFavoriteClick: ((PokemonPreview, View) -> Unit)? = null,
) : ListAdapter<PokemonCardItem, PokemonAdapter.PokemonViewHolder>(PokemonDiffCallback) {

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

        fun bind(item: PokemonCardItem) {
            val pokemon = item.pokemon
            val context = binding.root.context

            binding.pokemonNumber.text = formatPokemonNumber(pokemon.id)
            binding.pokemonName.text = formatPokemonName(pokemon.name)
            binding.pokemonImage.applyArtworkRing(
                TypeColors.color(context, item.primaryType),
            )
            binding.pokemonImage.load(PokeApiClient.artworkUrl(pokemon.id)) {
                crossfade(true)
                placeholder(R.drawable.ic_pokeball)
                error(R.drawable.ic_pokeball)
            }
            binding.favoriteButton.setImageResource(
                if (item.isFavorite) R.drawable.ic_favorite_on else R.drawable.ic_favorite_off,
            )
            binding.favoriteButton.contentDescription = context.getString(
                if (item.isFavorite) R.string.favorite_remove else R.string.favorite_add,
            )
            if (item.isFavorite) {
                FavoriteCardStyle.apply(binding.root, isFavorite = true)
            } else {
                binding.root.strokeColor = ContextCompat.getColor(context, R.color.app_line)
                binding.root.strokeWidth =
                    (context.resources.displayMetrics.density).toInt().coerceAtLeast(1)
                binding.root.cardElevation = 0f
                binding.root.outlineSpotShadowColor = Color.TRANSPARENT
                binding.root.outlineAmbientShadowColor = Color.TRANSPARENT
            }

            val favoriteClick = onFavoriteClick
            binding.favoriteButton.isEnabled = favoriteClick != null
            binding.favoriteButton.isClickable = favoriteClick != null
            if (favoriteClick == null) {
                binding.favoriteButton.setOnClickListener(null)
            } else {
                binding.favoriteButton.setOnClickListener { button ->
                    favoriteClick(pokemon, button)
                }
            }
            binding.root.setOnClickListener { onPokemonClick(pokemon) }
        }
    }

    private object PokemonDiffCallback : DiffUtil.ItemCallback<PokemonCardItem>() {
        override fun areItemsTheSame(oldItem: PokemonCardItem, newItem: PokemonCardItem): Boolean =
            oldItem.pokemon.id == newItem.pokemon.id

        override fun areContentsTheSame(oldItem: PokemonCardItem, newItem: PokemonCardItem): Boolean =
            oldItem == newItem
    }
}
