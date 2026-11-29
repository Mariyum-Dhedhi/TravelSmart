package io.shiftai.travelsmart.fragments.home.plan

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import io.shiftai.travelsmart.R
import io.shiftai.travelsmart.adaptors.HomeViewPagerAdaptor
import io.shiftai.travelsmart.databinding.FragmentPlanDetailsBinding
import io.shiftai.travelsmart.data.Plan
import io.shiftai.travelsmart.util.PdfSaver
import io.shiftai.travelsmart.util.sendBookingRequest
import io.shiftai.travelsmart.util.showBottomNavigationView
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class PlanDetailsFragment : Fragment(R.layout.fragment_plan_details) {
    private lateinit var binding: FragmentPlanDetailsBinding
    private val args by navArgs<PlanDetailsFragmentArgs>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        showBottomNavigationView()
        binding = FragmentPlanDetailsBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val plan = args.plan

        binding.apply {
            budget.text = "Rs. ${plan.formattedBudget()}"
            planTitle.text = plan.planTitle
            Glide.with(this@PlanDetailsFragment).load(plan.coverImage()).into(imgPlan)
            daysNum.text = "${plan.formattedNumOfDays()} Days"
            reviewTxt.text = "${plan.formattedReview()} out of 5"
            planDesc.text = plan.planDesc
            included.text = plan.included
            excluded.text = plan.excluded
        }

        binding.back.setOnClickListener {
            val bundle = Bundle().apply {
                putParcelable("plan", plan)
            }
            findNavController().navigate(R.id.action_planDetailsFragment_to_planFragment, bundle)
        }

        binding.download.setOnClickListener {
            generateAndPrintPDF(plan)
        }

        binding.book.setOnClickListener {
            sendBookingRequest(plan) {
                findNavController().navigate(R.id.action_planDetailsFragment_to_homeFragment)
            }
        }

        val fragments = listOf(
            PlanPagerFragment.newInstance(plan)
        )

        val adapter = HomeViewPagerAdaptor(fragments, childFragmentManager, lifecycle)
        binding.viewpagerDays.adapter = adapter
    }

    /** Saves the screen as shown as a one-page PDF. */
    fun generateAndPrintPDF(plan: Plan) {
        val view = binding.root
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(view.width, view.height, 1).create()
        val page = document.startPage(pageInfo)
        view.draw(page.canvas)
        document.finishPage(page)

        val savedTo = PdfSaver.save(requireContext(), document, plan.planTitle.ifBlank { "plan" } + " details.pdf")
        document.close()
        val message = if (savedTo != null) "PDF saved to $savedTo" else "Could not save the PDF"
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
}