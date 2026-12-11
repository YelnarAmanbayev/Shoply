package com.shoply.shopping

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shoply.shopping.R

class FavoritesFragment : Fragment(R.layout.fragment_list) {

    private lateinit var database: ShopDatabase
    private lateinit var list: RecyclerView
    private lateinit var empty: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = (requireActivity() as MainActivity).database

        view.findViewById<TextView>(R.id.list_title).text = "Избранное"

        list = view.findViewById(R.id.items_list)
        empty = view.findViewById(R.id.empty_text)

        list.layoutManager = GridLayoutManager(requireContext(), 2)

        loadItems()
    }

    private fun loadItems() {
        val products = database.getProducts(favoritesOnly = true)

        empty.visibility = if (products.isEmpty()) {
            View.VISIBLE
        } else {
            View.GONE
        }

        list.adapter = ProductAdapter(
            products,
            { product ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(product.name)
                    .setMessage(
                        "${product.description}\n\n${product.price} ₸"
                    )
                    .setNegativeButton("Закрыть", null)
                    .setPositiveButton("В корзину") { _, _ ->
                        database.addToCart(product.id)
                    }
                    .show()
            },
            { product ->
                database.toggleFavorite(product.id)
                loadItems()
            }
        )
    }
}