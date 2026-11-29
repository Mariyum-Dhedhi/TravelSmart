package io.shiftai.travelsmart.fragments.home.trips

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import io.shiftai.travelsmart.R
import io.shiftai.travelsmart.databinding.FragmentCategoryBinding
import io.shiftai.travelsmart.planner.PlaceCatalog

/** Step 2 of planning a trip: which activities the traveller likes. */
class CategoryFragment : Fragment(R.layout.fragment_category) {
    private lateinit var binding: FragmentCategoryBinding
    private val args by navArgs<CategoryFragmentArgs>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCategoryBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val plan = args.plan

        // Each activity card: its checkbox, its image and the category name the planner uses
        val choices: List<Triple<CheckBox, View, String>> = binding.run {
            listOf(
                Triple(checkFood, food, PlaceCatalog.FOOD),
                Triple(checkNature, nature, PlaceCatalog.NATURE),
                Triple(checkCulture, culture, PlaceCatalog.CULTURE),
                Triple(checkBeach, beach, PlaceCatalog.BEACH),
                Triple(checkAdventure, adventure, PlaceCatalog.ADVENTURE),
                Triple(checkLuxury, luxury, PlaceCatalog.LUXURY),
                Triple(checkShopping, shopping, PlaceCatalog.SHOPPING),
                Triple(checkArt, art, PlaceCatalog.ART_MUSIC),
            )
        }

        for ((check, image, category) in choices) {
            check.isChecked = category in plan.categories
            image.setOnClickListener { check.isChecked = !check.isChecked }
        }

        binding.next.setOnClickListener {
            // No activity chosen means "show me a bit of everything"
            val selected = choices.filter { it.first.isChecked }.map { it.third }
            val bundle = Bundle().apply { putParcelable("plan", plan.copy(categories = selected)) }
            findNavController().navigate(R.id.action_categoryFragment_to_finalizeFragment, bundle)
        }

        binding.back.setOnClickListener {
            findNavController().navigate(R.id.action_categoryFragment_to_datesFragment)
        }
    }
}
