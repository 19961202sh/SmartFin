package com.example.smartfin.smartffin.ui.dashboard

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.smartfin.R
import com.example.smartfin.smartffin.data.PreferenceManager
import com.example.smartfin.smartffin.data.Transaction
import com.example.smartfin.databinding.FragmentDashboardBinding
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.components.XAxis
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()
    private val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        try {
            _binding = FragmentDashboardBinding.inflate(inflater, container, false)
            return binding.root
        } catch (e: Exception) {
            Log.e("DashboardFragment", "Error in onCreateView: ${e.message}")
            throw e
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            setupUI()
            observeViewModel()
        } catch (e: Exception) {
            Log.e("DashboardFragment", "Error in onViewCreated: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun setupUI() {
        setupPieChart()
        setupBarChart()
        setupLineCharts()
    }

    private fun observeViewModel() {
        setupObservers()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupObservers() {
        viewModel.totalBalance.observe(viewLifecycleOwner) { balance ->
            try {
                binding.tvTotalBalance.text = formatCurrency(balance ?: 0.0)
            } catch (e: Exception) {
                e.printStackTrace()
                binding.tvTotalBalance.text = formatCurrency(0.0)
            }
        }

        viewModel.totalIncome.observe(viewLifecycleOwner) { income ->
            try {
                binding.tvTotalIncome.text = formatCurrency(income ?: 0.0)
            } catch (e: Exception) {
                e.printStackTrace()
                binding.tvTotalIncome.text = formatCurrency(0.0)
            }
        }

        viewModel.totalExpense.observe(viewLifecycleOwner) { expense ->
            try {
                binding.tvTotalExpense.text = formatCurrency(expense ?: 0.0)
            } catch (e: Exception) {
                e.printStackTrace()
                binding.tvTotalExpense.text = formatCurrency(0.0)
            }
        }

        viewModel.categorySpending.observe(viewLifecycleOwner) { spending ->
            try {
                updatePieChart(spending ?: emptyMap())
                updateBarChart(spending ?: emptyMap())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            try {
                val oldTransactions = transactions.map {
                    com.example.smartfin.smartffin.data.Transaction(
                        id = it.id.toString(),
                        title = it.title,
                        amount = it.amount,
                        category = it.category,
                        type = com.example.smartfin.smartffin.data.Transaction.Type.valueOf(it.type.name),
                        date = it.date.time
                    )
                }
                updateLineCharts(oldTransactions)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupPieChart() {
        try {
            binding.pieChart.apply {
                description.isEnabled = false
                legend.isEnabled = true
                setHoleColor(ContextCompat.getColor(requireContext(), android.R.color.transparent))
                setTransparentCircleColor(ContextCompat.getColor(requireContext(), android.R.color.transparent))
                setEntryLabelColor(ContextCompat.getColor(requireContext(), android.R.color.black))
                setEntryLabelTextSize(12f)
                setUsePercentValues(true)
                setDrawEntryLabels(true)
                setDrawHoleEnabled(true)
                setHoleRadius(50f)
                setTransparentCircleRadius(55f)
                setRotationEnabled(true)
                setHighlightPerTapEnabled(true)
                animateY(1000)
                setNoDataText("No transactions yet")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updatePieChart(spending: Map<String, Double>) {
        try {
            if (spending.isEmpty()) {
                binding.pieChart.setNoDataText("No transactions yet")
                binding.pieChart.invalidate()
                return
            }

            // Calculate total income and expense
            val totalIncome = spending.filter { it.key.startsWith("Income:") }.values.sum()
            val totalExpense = spending.filter { it.key.startsWith("Expense:") }.values.sum()
            val total = totalIncome + totalExpense

            if (total == 0.0) {
                binding.pieChart.setNoDataText("No transactions yet")
                binding.pieChart.invalidate()
                return
            }

            val entries = listOf(
                PieEntry(totalIncome.toFloat(), "Income"),
                PieEntry(totalExpense.toFloat(), "Expense")
            )

            val dataSet = PieDataSet(entries, "Income vs Expense").apply {
                colors = listOf(
                    ContextCompat.getColor(requireContext(), R.color.green),
                    ContextCompat.getColor(requireContext(), R.color.red)
                )
                valueFormatter = PercentFormatter(binding.pieChart)
                valueTextSize = 16f
                valueTextColor = ContextCompat.getColor(requireContext(), android.R.color.black)
            }

            binding.pieChart.data = PieData(dataSet)
            binding.pieChart.invalidate()
        } catch (e: Exception) {
            e.printStackTrace()
            binding.pieChart.setNoDataText("Error loading data")
            binding.pieChart.invalidate()
        }
    }

    private fun setupBarChart() {
        try {
            binding.barChart.apply {
                description.isEnabled = false
                legend.isEnabled = true
                legend.textSize = 12f
                legend.textColor = ContextCompat.getColor(requireContext(), android.R.color.black)
                setDrawGridBackground(false)
                setDrawBarShadow(false)
                setDrawValueAboveBar(true)
                setPinchZoom(false)
                setDrawGridBackground(false)
                setTouchEnabled(true)
                setNoDataText("No transactions yet")
                setExtraOffsets(20f, 20f, 20f, 20f)

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    granularity = 1f
                    setCenterAxisLabels(false)
                    setAvoidFirstLastClipping(false)
                    textSize = 10f
                    textColor = ContextCompat.getColor(requireContext(), android.R.color.black)
                    labelRotationAngle = 45f
                }

                axisLeft.apply {
                    setDrawGridLines(true)
                    axisMinimum = 0f
                    textSize = 10f
                    textColor = ContextCompat.getColor(requireContext(), android.R.color.black)
                    valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            return formatCurrency(value.toDouble())
                        }
                    }
                }

                axisRight.isEnabled = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateBarChart(spending: Map<String, Double>) {
        try {
            if (spending.isEmpty()) {
                binding.barChart.setNoDataText("No transactions yet")
                binding.barChart.invalidate()
                return
            }

            val expenseCategories = spending.filter { it.key.startsWith("Expense:") }

            if (expenseCategories.isEmpty()) {
                binding.barChart.setNoDataText("No expenses yet")
                binding.barChart.invalidate()
                return
            }

            // Create entries with proper x-axis positions
            val expenseEntries = expenseCategories.entries.mapIndexed { index, (category, amount) ->
                BarEntry(index.toFloat(), amount.toFloat(), category.removePrefix("Expense: "))
            }

            val expenseDataSet = BarDataSet(expenseEntries, "Expense Categories").apply {
                color = ContextCompat.getColor(requireContext(), R.color.red)
                valueTextSize = 10f
                valueTextColor = ContextCompat.getColor(requireContext(), android.R.color.black)
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return formatCurrency(value.toDouble())
                    }
                }
            }

            // Set up x-axis labels
            binding.barChart.xAxis.apply {
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        return if (value >= 0 && value < expenseCategories.size) {
                            expenseCategories.entries.elementAt(value.toInt()).key.removePrefix("Expense: ")
                        } else {
                            ""
                        }
                    }
                }
                labelCount = expenseCategories.size
                setCenterAxisLabels(false)
                setAvoidFirstLastClipping(false)
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                labelRotationAngle = 45f
            }

            val data = BarData(expenseDataSet).apply {
                barWidth = 0.5f
            }

            binding.barChart.data = data
            binding.barChart.invalidate()
        } catch (e: Exception) {
            e.printStackTrace()
            binding.barChart.setNoDataText("Error loading data")
            binding.barChart.invalidate()
        }
    }

    private fun setupLineCharts() {
        try {
            val commonSetup: com.github.mikephil.charting.charts.LineChart.() -> Unit = {
                description.isEnabled = false
                legend.isEnabled = false
                setTouchEnabled(true)
                setPinchZoom(true)
                
                // Configure x-axis to show dates clearly
                xAxis.apply {
                    valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            return try {
                                dateFormat.format(Date(value.toLong()))
                            } catch (e: Exception) {
                                ""
                            }
                        }
                    }
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 86400000f // 1 day in milliseconds
                    setLabelCount(5, true)
                    setAvoidFirstLastClipping(true)
                    setDrawGridLines(false)
                    labelRotationAngle = 0f // Remove rotation
                    setCenterAxisLabels(false)
                    setDrawLabels(true)
                    textColor = ContextCompat.getColor(requireContext(), android.R.color.black)
                    textSize = 10f
                    yOffset = 4f // Add some space below labels
                }

                axisLeft.apply {
                    valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            return formatCurrency(value.toDouble())
                        }
                    }
                    setDrawGridLines(true)
                    setDrawAxisLine(true)
                    textColor = ContextCompat.getColor(requireContext(), android.R.color.black)
                    textSize = 10f
                }

                axisRight.isEnabled = false
                setNoDataText("No data available")
                
                // Add extra padding to ensure labels are visible
                setExtraOffsets(10f, 10f, 10f, 10f)
            }

            binding.incomeChart.apply(commonSetup)
            binding.expenseChart.apply(commonSetup)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateLineCharts(transactions: List<Transaction>) {
        try {
            // Group transactions by day to prevent overlapping
            val incomeEntries = transactions
                .filter { it.type == Transaction.Type.INCOME }
                .groupBy { 
                    val calendar = Calendar.getInstance()
                    calendar.timeInMillis = it.date
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    calendar.timeInMillis
                }
                .map { (date, transactions) ->
                    Entry(date.toFloat(), transactions.sumOf { it.amount }.toFloat())
                }
                .sortedBy { it.x }

            val expenseEntries = transactions
                .filter { it.type == Transaction.Type.EXPENSE }
                .groupBy { 
                    val calendar = Calendar.getInstance()
                    calendar.timeInMillis = it.date
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    calendar.timeInMillis
                }
                .map { (date, transactions) ->
                    Entry(date.toFloat(), transactions.sumOf { it.amount }.toFloat())
                }
                .sortedBy { it.x }

            // Update income chart
            if (incomeEntries.isNotEmpty()) {
                val incomeDataSet = LineDataSet(incomeEntries, "Income").apply {
                    color = ContextCompat.getColor(requireContext(), R.color.green)
                    setDrawCircles(true)
                    setDrawValues(true)
                    lineWidth = 2f
                    circleRadius = 4f
                    valueTextSize = 10f
                }
                binding.incomeChart.data = LineData(incomeDataSet)
            } else {
                binding.incomeChart.clear()
            }

            // Update expense chart
            if (expenseEntries.isNotEmpty()) {
                val expenseDataSet = LineDataSet(expenseEntries, "Expense").apply {
                    color = ContextCompat.getColor(requireContext(), R.color.red)
                    setDrawCircles(true)
                    setDrawValues(true)
                    lineWidth = 2f
                    circleRadius = 4f
                    valueTextSize = 10f
                }
                binding.expenseChart.data = LineData(expenseDataSet)
            } else {
                binding.expenseChart.clear()
            }

            binding.incomeChart.invalidate()
            binding.expenseChart.invalidate()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun formatCurrency(amount: Double): String {
        val preferenceManager = PreferenceManager(requireContext())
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
} 