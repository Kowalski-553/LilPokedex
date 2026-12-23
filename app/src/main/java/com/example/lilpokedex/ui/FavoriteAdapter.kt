package com.example.lilpokedex.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.lilpokedex.R
import com.example.lilpokedex.data.api.PokeApiClient
import com.example.lilpokedex.data.model.PokemonPreview
import com.example.lilpokedex.databinding.ItemFavoriteBinding
import com.example.lilpokedex.databinding.ViewStatRowBinding
import com.example.lilpokedex.ui.design.TypeColors
import com.example.lilpokedex.ui.design.applyArtworkRing
import com.example.lilpokedex.ui.design.applyTypeChip
import com.example.lilpokedex.viewmodel.FavoriteDetailState

data class FavoriteCardItem(
    val pokemon: PokemonPreview,
    val detailState: FavoriteDetailState?,
    val isExpanded: Boolean,
)

class FavoriteAdapter(
    private val onPokemonClick: (PokemonPreview) -> Unit,
    private val onRemoveAnimation: (View) -> Unit,
    private val onRemoveClick: (PokemonPreview) -> Unit,
    private val onToggleDetails: (PokemonPreview) -> Unit,
    private val onRetryDetails: (PokemonPreview) -> Unit,
    private val onDetailsNeeded: (PokemonPreview) -> Unit,
) : ListAdapter<FavoriteCardItem, FavoriteAdapter.FavoriteViewHolder>(FavoriteDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val binding = ItemFavoriteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FavoriteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: FavoriteViewHolder) {
        super.onViewRecycled(holder)
        holder.reset()
    }

    inner class FavoriteViewHolder(
        private val binding: ItemFavoriteBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        private var heightAnimator: ValueAnimator? = null
        private var boundId: Int? = null
        private var boundExpanded: Boolean? = null
        private var isRemoving = false

        fun bind(item: FavoriteCardItem) {
            val pokemon = item.pokemon
            val context = binding.root.context
            val isSamePokemon = boundId == pokemon.id
            val previousExpanded = if (isSamePokemon) boundExpanded else null

            if (!isRemoving || !isSamePokemon) {
                isRemoving = false
                binding.root.animate().cancel()
                binding.root.alpha = 1f
                binding.favoriteButton.isEnabled = true
                binding.favoriteButton.isClickable = true
            }

            binding.pokemonNumber.text = formatPokemonNumber(pokemon.id)
            binding.pokemonName.text = formatPokemonName(pokemon.name)
            FavoriteCardStyle.apply(binding.root, isFavorite = true)

            val detail = (item.detailState as? FavoriteDetailState.Success)?.detail
            val primaryType = detail?.types?.firstOrNull()
            binding.pokemonImage.applyArtworkRing(TypeColors.color(context, primaryType))
            binding.pokemonImage.load(PokeApiClient.artworkUrl(pokemon.id)) {
                crossfade(true)
                placeholder(R.drawable.ic_pokeball)
                error(R.drawable.ic_pokeball)
            }
            if (primaryType == null) {
                binding.pokemonTypes.isVisible = false
            } else {
                binding.pokemonTypes.isVisible = true
                binding.pokemonTypes.applyTypeChip(primaryType)
            }
            bindDetailState(item, context)

            binding.root.setOnClickListener { onPokemonClick(pokemon) }
            binding.detailsToggle.setOnClickListener { onToggleDetails(pokemon) }
            binding.detailRetryButton.setOnClickListener { onRetryDetails(pokemon) }
            binding.favoriteButton.setOnClickListener {
                if (isRemoving) return@setOnClickListener
                isRemoving = true
                binding.favoriteButton.isEnabled = false
                onRemoveAnimation(binding.favoriteButton)
                binding.root.animate()
                    .alpha(0f)
                    .setStartDelay(REMOVE_START_DELAY_MS)
                    .setDuration(REMOVE_FADE_DURATION_MS)
                    .withEndAction { onRemoveClick(pokemon) }
                    .start()
            }

            val shouldAnimate = previousExpanded != null && previousExpanded != item.isExpanded
            renderExpanded(item, shouldAnimate)
            boundId = pokemon.id
            boundExpanded = item.isExpanded

            if (item.detailState == null) {
                binding.root.post {
                    if (boundId == pokemon.id) {
                        onDetailsNeeded(pokemon)
                    }
                }
            }
        }

        private fun bindDetailState(item: FavoriteCardItem, context: Context) {
            when (val state = item.detailState) {
                null, FavoriteDetailState.Loading -> {
                    binding.detailProgress.isVisible = true
                    binding.detailErrorGroup.isVisible = false
                    binding.detailContent.isVisible = false
                }

                is FavoriteDetailState.Error -> {
                    binding.detailProgress.isVisible = false
                    binding.detailErrorGroup.isVisible = true
                    binding.detailContent.isVisible = false
                    binding.detailErrorMessage.text = if (state.message.isNullOrBlank()) {
                        context.getString(R.string.pokemon_load_error)
                    } else {
                        context.getString(R.string.pokemon_load_error_with_details, state.message)
                    }
                }

                is FavoriteDetailState.Success -> {
                    binding.detailProgress.isVisible = false
                    binding.detailErrorGroup.isVisible = false
                    binding.detailContent.isVisible = true
                    bindDetail(state, context)
                }
            }
        }

        private fun bindDetail(state: FavoriteDetailState.Success, context: Context) {
            val detail = state.detail
            binding.detailHeight.text = context.getString(
                R.string.pokemon_height_format,
                detail.heightMeters,
            )
            binding.detailWeight.text = context.getString(
                R.string.pokemon_weight_format,
                detail.weightKg,
            )

            val stats = detail.stats.associate { stat -> stat.name to stat.value }
            val typeColor = TypeColors.color(context, detail.types.firstOrNull())
            bindStatRow(binding.detailStatHp, R.string.stat_hp, stats[STAT_HP], context, typeColor)
            bindStatRow(
                binding.detailStatAttack,
                R.string.stat_attack,
                stats[STAT_ATTACK],
                context,
                typeColor,
            )
            bindStatRow(
                binding.detailStatDefense,
                R.string.stat_defense,
                stats[STAT_DEFENSE],
                context,
                typeColor,
            )
            bindStatRow(
                binding.detailStatSpecialAttack,
                R.string.stat_special_attack,
                stats[STAT_SPECIAL_ATTACK],
                context,
                typeColor,
            )
            bindStatRow(
                binding.detailStatSpecialDefense,
                R.string.stat_special_defense,
                stats[STAT_SPECIAL_DEFENSE],
                context,
                typeColor,
            )
            bindStatRow(
                binding.detailStatSpeed,
                R.string.stat_speed,
                stats[STAT_SPEED],
                context,
                typeColor,
            )

            binding.detailAbilities.text = detail.abilities
                .joinToString(ABILITY_SEPARATOR) { ability -> formatPokemonName(ability) }
                .ifEmpty { context.getString(R.string.value_unknown) }
        }

        private fun bindStatRow(
            row: ViewStatRowBinding,
            @StringRes labelRes: Int,
            value: Int?,
            context: Context,
            typeColor: Int,
        ) {
            row.statLabel.setText(labelRes)
            val valueText = value?.toString() ?: context.getString(R.string.value_unknown)
            row.statValue.text = valueText
            row.statBar.setStat(value ?: 0, typeColor)
            row.statBar.contentDescription = context.getString(labelRes) + ": " + valueText
        }

        private fun renderExpanded(item: FavoriteCardItem, animate: Boolean) {
            val expanded = item.isExpanded
            val container = binding.detailsContainer
            binding.detailsToggleText.setText(
                if (expanded) R.string.favorite_details_collapse else R.string.favorite_details_expand,
            )
            heightAnimator?.cancel()
            heightAnimator = null

            if (!animate) {
                binding.detailsArrow.rotation = if (expanded) 180f else 0f
                container.alpha = 1f
                container.layoutParams = container.layoutParams.apply {
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                }
                container.visibility = if (expanded) View.VISIBLE else View.GONE
                return
            }

            binding.detailsArrow.animate()
                .rotation(if (expanded) 180f else 0f)
                .setDuration(EXPAND_ARROW_DURATION_MS)
                .start()

            if (expanded) {
                container.visibility = View.VISIBLE
                container.alpha = 0f
                container.layoutParams = container.layoutParams.apply { height = 0 }
                val targetHeight = measureContainerHeight()
                val animator = ValueAnimator.ofInt(0, targetHeight).apply {
                    duration = EXPAND_DURATION_MS
                    addUpdateListener { animation ->
                        val value = animation.animatedValue as Int
                        container.layoutParams = container.layoutParams.apply { height = value }
                        container.alpha = if (targetHeight > 0) {
                            value.toFloat() / targetHeight
                        } else {
                            1f
                        }
                    }
                    addListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            if (heightAnimator !== animation) return
                            heightAnimator = null
                            container.layoutParams = container.layoutParams.apply {
                                height = ViewGroup.LayoutParams.WRAP_CONTENT
                            }
                            container.alpha = 1f
                        }
                    })
                }
                heightAnimator = animator
                animator.start()
            } else {
                val startHeight = if (container.height > 0) {
                    container.height
                } else {
                    measureContainerHeight()
                }
                container.visibility = View.VISIBLE
                val animator = ValueAnimator.ofInt(startHeight, 0).apply {
                    duration = EXPAND_DURATION_MS
                    addUpdateListener { animation ->
                        val value = animation.animatedValue as Int
                        container.layoutParams = container.layoutParams.apply { height = value }
                        container.alpha = if (startHeight > 0) {
                            value.toFloat() / startHeight
                        } else {
                            0f
                        }
                    }
                    addListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            if (heightAnimator !== animation) return
                            heightAnimator = null
                            container.visibility = View.GONE
                            container.layoutParams = container.layoutParams.apply {
                                height = ViewGroup.LayoutParams.WRAP_CONTENT
                            }
                            container.alpha = 1f
                        }
                    })
                }
                heightAnimator = animator
                animator.start()
            }
        }

        private fun measureContainerHeight(): Int {
            val container = binding.detailsContainer
            val parent = container.parent as? View
            val width = if (container.width > 0) {
                container.width
            } else {
                parent?.width ?: binding.root.width
            }
            val widthSpec = View.MeasureSpec.makeMeasureSpec(
                width.coerceAtLeast(0),
                View.MeasureSpec.EXACTLY,
            )
            val heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            container.measure(widthSpec, heightSpec)
            return container.measuredHeight
        }

        fun reset() {
            heightAnimator?.cancel()
            heightAnimator = null
            binding.root.animate().cancel()
            binding.detailsArrow.animate().cancel()
            binding.root.alpha = 1f
            binding.favoriteButton.isEnabled = true
            binding.favoriteButton.isClickable = true
            binding.detailsContainer.visibility = View.GONE
            binding.detailsContainer.alpha = 1f
            binding.detailsContainer.layoutParams = binding.detailsContainer.layoutParams.apply {
                height = ViewGroup.LayoutParams.WRAP_CONTENT
            }
            binding.detailsArrow.rotation = 0f
            boundId = null
            boundExpanded = null
            isRemoving = false
        }
    }

    private object FavoriteDiffCallback : DiffUtil.ItemCallback<FavoriteCardItem>() {
        override fun areItemsTheSame(oldItem: FavoriteCardItem, newItem: FavoriteCardItem): Boolean =
            oldItem.pokemon.id == newItem.pokemon.id

        override fun areContentsTheSame(oldItem: FavoriteCardItem, newItem: FavoriteCardItem): Boolean =
            oldItem == newItem
    }

    private companion object {
        const val ABILITY_SEPARATOR = ", "
        const val REMOVE_START_DELAY_MS = 250L
        const val REMOVE_FADE_DURATION_MS = 300L
        const val EXPAND_DURATION_MS = 220L
        const val EXPAND_ARROW_DURATION_MS = 200L

        const val STAT_HP = "hp"
        const val STAT_ATTACK = "attack"
        const val STAT_DEFENSE = "defense"
        const val STAT_SPECIAL_ATTACK = "special-attack"
        const val STAT_SPECIAL_DEFENSE = "special-defense"
        const val STAT_SPEED = "speed"
    }
}
