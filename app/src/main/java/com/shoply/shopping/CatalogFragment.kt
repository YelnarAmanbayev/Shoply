package com.shoply.shopping

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shoply.shopping.R

class CartFragment : Fragment(R.layout.fragment_list) {
    private lateinit var database: ShopDatabase
    private lateinit var content: LinearLayout
    private lateinit var empty: TextView
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        database = (requireActivity() as MainActivity).database
        view.findViewById<TextView>(R.id.list_title).text = "Корзина"
        view.findViewById<RecyclerView>(R.id.items_list).visibility = View.GONE
        content = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        val parent = view as LinearLayout
        parent.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        empty = TextView(requireContext()).apply { text = "Корзина пока пуста"; gravity = Gravity.CENTER; setTextColor(resources.getColor(
            R.color.shoply_muted, null)) }
        loadCart()
    }
    private fun loadCart() {
        content.removeAllViews()
        val items = database.getCart()
        if (items.isEmpty()) content.addView(empty, LinearLayout.LayoutParams(-1, -1))
        var total = 0
        items.forEach { item ->
            total += item.price * item.quantity
            val row = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL; setPadding(14, 12, 14, 12); setBackgroundResource(
                R.drawable.bg_input) }
            val title = TextView(requireContext()).apply { text = "${item.emoji}  ${item.name}"; textSize = 16f; setTextColor(resources.getColor(
                R.color.shoply_text, null)) }
            val details = TextView(requireContext()).apply { text = "${item.price} ₸ × ${item.quantity} = ${item.price * item.quantity} ₸"; setTextColor(resources.getColor(
                R.color.shoply_muted, null)) }
            val controls = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
            val minus = Button(requireContext()).apply { text = "−"; setOnClickListener { database.changeQuantity(item.id, -1); loadCart() } }
            val plus = Button(requireContext()).apply { text = "+"; setOnClickListener { database.changeQuantity(item.id, 1); loadCart() } }
            controls.addView(minus); controls.addView(plus)
            row.addView(title); row.addView(details); row.addView(controls)
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
            content.addView(row, params)
        }
        if (items.isNotEmpty()) {
            val totalText = TextView(requireContext()).apply { text = "Итого: $total ₸"; textSize = 20f; setTextColor(resources.getColor(
                R.color.shoply_text, null)); setPadding(4, 12, 4, 12) }
            val checkout = Button(requireContext()).apply { text = "Оформить заказ"; setOnClickListener {
                MaterialAlertDialogBuilder(requireContext()).setTitle("Подтверждение заказа").setMessage("Сумма заказа: $total ₸").setNegativeButton("Отмена", null).setPositiveButton("Подтвердить") { _, _ ->
                    if (database.createOrder()) { Toast.makeText(requireContext(), "Заказ успешно оформлен", Toast.LENGTH_LONG).show(); loadCart() }
                }.show()
            } }
            content.addView(totalText); content.addView(checkout)
        }
    }
}

class CatalogFragment : Fragment(R.layout.fragment_catalog) {

    private lateinit var database: ShopDatabase
    private lateinit var search: EditText
    private lateinit var category: Spinner
    private lateinit var list: RecyclerView

    private val categories = listOf(
        "Все",
        "Электроника",
        "Одежда",
        "Аксессуары",
        "Для дома",
        "Спорт"
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = (requireActivity() as MainActivity).database

        search = view.findViewById(R.id.search_input)
        category = view.findViewById(R.id.category_spinner)
        list = view.findViewById(R.id.products_list)

        list.layoutManager = GridLayoutManager(requireContext(), 2)

        category.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        category.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    loadProducts()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        search.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                loadProducts()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        search.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEARCH) {
                loadProducts()
                true
            } else {
                false
            }
        }

        loadProducts()
    }

    private fun loadProducts() {
        if (!::database.isInitialized || !::list.isInitialized) return

        val products = database.getProducts(
            search.text.toString(),
            category.selectedItem?.toString() ?: "Все"
        )

        list.adapter = ProductAdapter(
            products,
            { product ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(product.name)
                    .setMessage(
                        "${product.description}\n\nЦена: ${product.price} ₸"
                    )
                    .setNegativeButton("Закрыть", null)
                    .setPositiveButton("В корзину") { _, _ ->
                        database.addToCart(product.id)

                        Toast.makeText(
                            requireContext(),
                            "Добавлено в корзину",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .show()
            },
            { product ->
                database.toggleFavorite(product.id)
                loadProducts()
            }
        )
    }
}