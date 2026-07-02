package dev.smolyakoff.fitness.features.workouts.presentation

import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import dev.smolyakoff.fitness.R
import dev.smolyakoff.fitness.databinding.FragmentWorkoutsBinding
import dev.smolyakoff.fitness.features.video.presentation.VideoFragment
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutType
import kotlinx.coroutines.launch

@AndroidEntryPoint
class WorkoutsFragment : Fragment() {


    private val viewModel: WorkoutsViewModel by viewModels()

    private var _binding: FragmentWorkoutsBinding? = null
    private val binding get() = _binding!!

    private val workoutsAdapter by lazy {
        WorkoutsAdapter { workout ->
            parentFragmentManager.commit {
                setReorderingAllowed(true)
                replace(
                    R.id.fragmentContainer,
                    VideoFragment.newInstance(
                        workout
                    )
                )
                addToBackStack(null)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWorkoutsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeUiState()
    }

    private fun setupViews() {
        binding.toolbar.title = getString(R.string.workouts_title)
        binding.errorState.errorText.setText(
            R.string.workouts_error
        )
        binding.errorState.retryButton.setOnClickListener {
            viewModel.onRetry()
        }
        setupRecyclerView()
        setupFilters()
        setupSearch()
    }

    private fun setupSearch() {
        val searchInput = binding.searchSection.workoutsSearch
        val savedQuery = viewModel.searchQuery.value

        if (searchInput.text?.toString() != savedQuery) {
            searchInput.setText(savedQuery)
            searchInput.setSelection(savedQuery.length)
        }

        searchInput.doAfterTextChanged {
            viewModel.onSearchQueryChanged(it?.toString().orEmpty())
        }
        searchInput.setOnEditorActionListener { _, _, _ ->
            WindowCompat.getInsetsController(requireActivity().window, searchInput)
                .hide(WindowInsetsCompat.Type.ime())
            searchInput.clearFocus()
            true
        }
    }

    private fun setupFilters() {
        val chipGroup = binding.filterSection.workoutTypeGroup

        WorkoutType.entries.forEach { type ->

            val chip = layoutInflater.inflate(
                R.layout.item_workout_filter_chip,
                chipGroup,
                false
            ) as Chip

            chip.id = ViewGroup.generateViewId()
            chip.text = getString(type.toResId())
            chip.tag = type

            chip.isChecked =
                viewModel.selectedFilter.value == type

            chipGroup.addView(chip)
        }
        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedType = checkedIds
                .singleOrNull()
                ?.let { group.findViewById<Chip>(it).tag as? WorkoutType }
            viewModel.onFilterSelected(selectedType)
        }
    }

    private fun setupRecyclerView() {
        binding.workoutsRecycler.apply {
            adapter = workoutsAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                viewModel.uiState.collect(::renderState)
            }
        }
    }

    private fun renderState(state: WorkoutsUiState) {

        val filtersEnabled =
            state !is WorkoutsUiState.Loading &&
                    state !is WorkoutsUiState.Error

        binding.searchSection.workoutsSearch.isEnabled =
            filtersEnabled

        binding.filterSection.workoutTypeGroup.children
            .forEach { chip ->
                chip.isEnabled = filtersEnabled
            }

        binding.loadingState.root.isVisible =
            state is WorkoutsUiState.Loading

        binding.workoutsRecycler.isVisible =
            state is WorkoutsUiState.Success

        binding.emptyState.root.isVisible =
            state is WorkoutsUiState.Empty ||
                    state is WorkoutsUiState.EmptySearch

        binding.errorState.root.isVisible =
            state is WorkoutsUiState.Error

        when (state) {
            is WorkoutsUiState.Success -> {
                workoutsAdapter.submitList(state.items)
            }

            WorkoutsUiState.Empty -> {
                workoutsAdapter.submitList(emptyList())

                binding.emptyState.emptyText.setText(
                    R.string.workouts_empty
                )
            }

            WorkoutsUiState.EmptySearch -> {
                workoutsAdapter.submitList(emptyList())

                binding.emptyState.emptyText.setText(
                    R.string.workouts_search_empty
                )
            }

            WorkoutsUiState.Error -> {
                workoutsAdapter.submitList(emptyList())
            }

            WorkoutsUiState.Loading -> Unit
        }
    }


    override fun onDestroyView() {
        binding.workoutsRecycler.adapter = null
        _binding = null
        super.onDestroyView()
    }

}
