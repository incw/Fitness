package dev.smolyakoff.fitness.features.video.presentation

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import dev.smolyakoff.fitness.R
import dev.smolyakoff.fitness.databinding.FragmentVideoBinding
import dev.smolyakoff.fitness.features.workouts.domain.Workout
import dev.smolyakoff.fitness.features.workouts.presentation.toResId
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

    private val playerListener = object : Player.Listener {
        override fun onPlayerError(error: PlaybackException) {
            val currentBinding = _binding ?: return
            Snackbar.make(
                currentBinding.root,
                R.string.video_playback_error,
                Snackbar.LENGTH_LONG,
            ).show()
        }
    }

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
        setupFullscreenButton()
        applyOrientationUi()
        observeUiState()
    }

    private fun setupViews() {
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

    private fun setupFullscreenButton() {
        binding.playerState.playerView
            .setFullscreenButtonClickListener { fullscreen ->
                requireActivity().requestedOrientation =
                    if (fullscreen) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    }
            }
    }

    private fun applyOrientationUi() {
        val isLandscape =
            resources.configuration.orientation ==
                Configuration.ORIENTATION_LANDSCAPE

        binding.toolbar.isVisible = !isLandscape
        binding.playerState.playerView
            .setFullscreenButtonState(isLandscape)

        val insetsController = WindowCompat.getInsetsController(
            requireActivity().window,
            binding.root
        )

        if (isLandscape) {
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat
                    .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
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

                    typeText.isVisible = state.workoutType != null
                    state.workoutType?.let { type ->
                        typeText.setText(type.toResId())
                    }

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
                exoPlayer.addListener(playerListener)
                binding.playerState.playerView.player = exoPlayer
                exoPlayer.setMediaItem(MediaItem.fromUri(videoUrl))
                exoPlayer.seekTo(viewModel.playbackPosition)
                exoPlayer.playWhenReady = viewModel.playWhenReady
                exoPlayer.prepare()
            }
    }

    private fun releasePlayer() {
        val currentPlayer = player ?: return

        viewModel.savePlaybackState(
            position = currentPlayer.currentPosition,
            playWhenReady = currentPlayer.playWhenReady,
        )

        binding.playerState.playerView.player = null
        currentPlayer.release()
        player = null
    }

    override fun onStop() {
        releasePlayer()
        super.onStop()
    }

    override fun onDestroyView() {
        releasePlayer()

        if (!requireActivity().isChangingConfigurations) {
            WindowCompat.getInsetsController(
                requireActivity().window,
                binding.root
            ).show(WindowInsetsCompat.Type.systemBars())

            requireActivity().requestedOrientation =
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }

        _binding = null
        super.onDestroyView()
    }

    companion object {
        fun newInstance(workout: Workout): VideoFragment {
            return VideoFragment().apply {
                arguments = Bundle(4).apply {
                    putInt(VideoArgs.WORKOUT_ID, workout.id)
                    putString(VideoArgs.TITLE, workout.title)
                    putString(VideoArgs.DESCRIPTION, workout.description)
                    putString(VideoArgs.WORKOUT_TYPE, workout.type?.name)
                }
            }
        }
    }

}
