package com.example.smartfin.smartffin.ui.budget

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.smartfin.R
import com.example.smartfin.smartffin.data.PreferenceManager
import com.example.smartfin.databinding.FragmentBudgetBinding
import com.example.smartfin.smartffin.util.NotificationHelper
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.AxisBase
import java.text.NumberFormat
import java.util.Locale
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class BudgetFragment : Fragment() {
    private var _binding: FragmentBudgetBinding? = null
    private val binding get() = _binding!!
    private lateinit var preferenceManager: PreferenceManager
    private val viewModel: BudgetViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(BudgetViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return BudgetViewModel(requireActivity().application, preferenceManager) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    private lateinit var notificationHelper: NotificationHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        try {
            _binding = FragmentBudgetBinding.inflate(inflater, container, false)
            preferenceManager = PreferenceManager(requireContext())
            notificationHelper = NotificationHelper(requireContext())
            return binding.root
        } catch (e: Exception) {
            Log.e("BudgetFragment", "Error in onCreateView: ${e.message}")
            throw e
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            setupUI()
            observeBudget()
        } catch (e: Exception) {
            Log.e("BudgetFragment", "Error in onViewCreated: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun setupUI() {
        setupBudgetChart()
        setupClickListeners()
        updateBudgetDisplay()
    }

    private fun setupClickListeners() {
        binding.btnSetBudget.setOnClickListener {
            showBudgetDialog()
        }
    }

    private fun showBudgetDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_set_budget, null)
        val etBudget = dialogView.findViewById<TextInputEditText>(R.id.etBudget)
        val etThreshold = dialogView.findViewById<TextInputEditText>(R.id.etThreshold)

        etBudget.setText(preferenceManager.getMonthlyBudget().toString())
        etThreshold.setText(preferenceManager.getBudgetWarningThreshold().toString())

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.set_budget)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { dialog, _ ->
                val budget = etBudget.text.toString().toDoubleOrNull() ?: 0.0
                val threshold = etThreshold.text.toString().toIntOrNull() ?: 20
                preferenceManager.setMonthlyBudget(budget)
                preferenceManager.setBudgetWarningThreshold(threshold)
                updateBudgetDisplay()
                checkBudgetWarnings()
                notificationHelper.showBudgetNotification(budget)
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun updateBudgetDisplay() {
        val budget = viewModel.budget.value ?: 0.0
        val expenses = viewModel.monthlyExpenses.value ?: 0.0
        val remaining = budget - expenses

        binding.tvBudgetAmount.text = formatCurrency(budget)
        binding.tvExpensesAmount.text = formatCurrency(expenses)
        binding.tvRemainingAmount.text = formatCurrency(remaining)

        // Update progress indicators
        val progress = if (budget > 0) (expenses / budget * 100).toInt() else 0
        binding.progressBudgetIndicator.progress = progress
        binding.progressBudgetBar.progress = progress

        // Update colors based on budget status
        val colorRes = when {
            expenses > budget -> R.color.error
            expenses > budget * (1 - (preferenceManager.getBudgetWarningThreshold() / 100.0)) -> R.color.warning
            else -> R.color.success
        }
        binding.progressBudgetIndicator.setIndicatorColor(ContextCompat.getColor(requireContext(), colorRes))
        binding.progressBudgetBar.progressTintList = ContextCompat.getColorStateList(requireContext(), colorRes)

        // Update status text
        binding.tvBudgetStatus.text = when {
            expenses > budget -> getString(R.string.budget_exceeded)
            expenses > budget * (1 - (preferenceManager.getBudgetWarningThreshold() / 100.0)) -> getString(R.string.budget_near_limit)
            else -> getString(R.string.budget_on_track)
        }

        // Update budget chart
        updateBudgetChart(budget, expenses, remaining)
    }

    private fun checkBudgetWarnings() {
        val expenses = viewModel.monthlyExpenses.value ?: 0.0
        when {
            expenses > preferenceManager.getMonthlyBudget() -> {
                showBudgetWarning(R.string.budget_exceeded)
            }
            expenses > preferenceManager.getMonthlyBudget() * (1 - (preferenceManager.getBudgetWarningThreshold() / 100.0)) -> {
                showBudgetWarning(R.string.budget_near_limit)
            }
        }
    }

    private fun showBudgetWarning(messageResId: Int) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.budget_warning)
            .setMessage(messageResId)
            .setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun setupBudgetChart() {
        val entries = ArrayList<BarEntry>()
        entries.add(BarEntry(0f, preferenceManager.getMonthlyBudget().toFloat()))
        entries.add(BarEntry(1f, preferenceManager.getMonthlyExpenses().toFloat()))
        entries.add(BarEntry(2f, preferenceManager.getBudgetRemaining().toFloat()))

        val dataSet = BarDataSet(entries, "Budget Overview")
        dataSet.colors = listOf(
            ContextCompat.getColor(requireContext(), R.color.yellow_500),
            ContextCompat.getColor(requireContext(), R.color.red),
            ContextCompat.getColor(requireContext(), R.color.green)
        )

        val data = BarData(dataSet)
        binding.barChart.data = data

        // Customize X-axis
        val xAxis = binding.barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = object : ValueFormatter() {
            override fun getAxisLabel(value: Float, axis: AxisBase?): String {
                return when (value) {
                    0f -> "Budget"
                    1f -> "Spent"
                    2f -> "Remaining"
                    else -> ""
                }
            }
        }

        // Customize Y-axis
        val yAxis = binding.barChart.axisLeft
        yAxis.setDrawGridLines(true)
        yAxis.axisMinimum = 0f

        // Remove right Y-axis
        binding.barChart.axisRight.isEnabled = false

        // Customize legend
        val legend = binding.barChart.legend
        legend.isEnabled = false

        // Customize description
        binding.barChart.description.isEnabled = false

        // Refresh chart
        binding.barChart.invalidate()
    }

    private fun updateBudgetChart(budget: Double, expenses: Double, remaining: Double) {
        try {
            val entries = listOf(
                BarEntry(0f, budget.toFloat(), "Monthly Budget"),
                BarEntry(1f, expenses.toFloat(), "Total Spent"),
                BarEntry(2f, remaining.toFloat(), "Amount Left")
            )

            val dataSet = BarDataSet(entries, "Budget Overview").apply {
                colors = listOf(
                    ContextCompat.getColor(requireContext(), R.color.yellow_500), // Yellow for Budget
                    ContextCompat.getColor(requireContext(), R.color.error),     // Red for Spent
                    ContextCompat.getColor(requireContext(), R.color.success)    // Green for Remaining
                )
                valueTextSize = 12f
                valueTextColor = ContextCompat.getColor(requireContext(), R.color.primary_text)
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return formatCurrency(value.toDouble())
                    }
                }
            }

            binding.barChart.data = BarData(dataSet).apply {
                barWidth = 0.3f
            }
            binding.barChart.invalidate()
        } catch (e: Exception) {
            e.printStackTrace()
            binding.barChart.setNoDataText("Error loading budget data")
            binding.barChart.invalidate()
        }
    }

    private fun formatCurrency(amount: Double): String {
        val currencyCode = preferenceManager.getSelectedCurrency()
        val numberFormat = NumberFormat.getCurrencyInstance(Locale.getDefault())
        
        // Get the currency symbol based on the selected currency code
        val currencySymbol = when (currencyCode) {
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "JPY" -> "¥"
            "INR" -> "₹"
            "AUD" -> "A$"
            "CAD" -> "C$"
            "CHF" -> "Fr"
            "CNY" -> "¥"
            "HKD" -> "HK$"
            "NZD" -> "NZ$"
            "SEK" -> "kr"
            "SGD" -> "S$"
            "KRW" -> "₩"
            "LKR" -> "රු"
            else -> "$" // Default to USD symbol
        }
        
        // Format the amount with the currency symbol
        return "$currencySymbol${numberFormat.format(amount).replace(Regex("[^0-9.,]"), "")}"
    }

    private fun observeBudget() {
        viewModel.budget.observe(viewLifecycleOwner) { updateBudgetDisplay() }
        viewModel.monthlyExpenses.observe(viewLifecycleOwner) { updateBudgetDisplay() }
    }

    override fun onResume() {
        super.onResume()
        updateBudgetDisplay()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 