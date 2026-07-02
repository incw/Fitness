package dev.smolyakoff.fitness.features.video.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.hilt.android.AndroidEntryPoint
import dev.smolyakoff.fitness.R
import dev.smolyakoff.fitness.databinding.FragmentVideoBinding
import dev.smolyakoff.fitness.features.workouts.domain.Workout
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class VideoFragment : Fragment() {

    @Inject
    lateinit var cacheDataSourceFactory: CacheDataSource.Factory
    private val viewModel: VideoViewModel by viewModels()
    private var _binding: FragmentVideoBinding? = null
    private val binding get() = _binding!!

    private var player: ExoPlayer? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeUiState()
    }

    private fun setupViews() {
        binding.toolbar.title = getString(R.string.video_title)

        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.emptyState.emptyText.setText(
            R.string.video_empty
        )

        binding.errorState.errorText.setText(
            R.string.video_error
        )

        binding.errorState.retryButton.setOnClickListener {
            viewModel.onRetry()
        }
    }


    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect {
                    renderState(it)
                }
            }
        }
    }

    private fun renderState(state: VideoUiState) {
        binding.playerState.root.isVisible =
            state is VideoUiState.Success

        binding.loadingState.root.isVisible =
            state is VideoUiState.Loading

        binding.emptyState.root.isVisible =
            state is VideoUiState.Empty

        binding.errorState.root.isVisible =
            state is VideoUiState.Error

        when (state) {
            is VideoUiState.Success -> {
                with(binding.playerState) {
                    titleText.text = state.title

                    descriptionText.text =
                        state.description

                    descriptionText.isVisible =
                        !state.description.isNullOrBlank()

                    durationText.isVisible =
                        state.durationMinutes != null

                    durationText.text =
                        state.durationMinutes?.let { minutes ->
                            getString(
                                R.string.workout_duration,
                                minutes
                            )
                        }
                }

                preparePlayer(state.videoUrl)
            }

            VideoUiState.Loading,
            VideoUiState.Empty,
            VideoUiState.Error -> {
                releasePlayer()
            }
        }
    }

    private fun preparePlayer(videoUrl: String) {
        if (player != null) return
        val mediaSourceFactory =
            DefaultMediaSourceFactory(requireContext())
                .setDataSourceFactory(cacheDataSourceFactory)
        player = ExoPlayer.Builder(requireContext())
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            .also { exoPlayer ->
                binding.playerState.playerView.player =
                    exoPlayer
                exoPlayer.setMediaItem(
                    MediaItem.fromUri(videoUrl)
                )
                exoPlayer.prepare()
                exoPlayer.playWhenReady = true
            }
    }


    private fun releasePlayer() {
        binding.playerState.playerView.player = null
        player?.release()
        player = null
    }

    override fun onStop() {
        player?.pause()
        super.onStop()
    }

    override fun onDestroyView() {
        releasePlayer()
        _binding = null
        super.onDestroyView()
    }


    companion object {
        const val ARG_WORKOUT_ID = "workout_id"
        const val ARG_TITLE = "title"
        const val ARG_DESCRIPTION = "description"

        fun newInstance(
            workout: Workout
        ): VideoFragment {
            return VideoFragment().apply {
                arguments = Bundle().apply {
                    putInt(
                        ARG_WORKOUT_ID,
                        workout.id
                    )
                    putString(
                        ARG_TITLE,
                        workout.title
                    )
                    putString(
                        ARG_DESCRIPTION,
                        workout.description
                    )
                }
            }
        }
    }

}
