package com.shoply.shopping

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductAdapter(
    private val items: List<Product>,
    private val onClick: (Product) -> Unit,
    private val onFavorite: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductHolder>() {

    class ProductHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.product_image)
        val name: TextView = view.findViewById(R.id.product_name)
        val category: TextView = view.findViewById(R.id.product_category)
        val price: TextView = view.findViewById(R.id.product_price)
        val favorite: TextView = view.findViewById(R.id.favorite_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ProductHolder, position: Int) {
        val product = items[position]

        val imageId = holder.itemView.context.resources.getIdentifier(
            product.imageName,
            "drawable",
            holder.itemView.context.packageName
        )

        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.name.text = product.name
        holder.category.text = product.category
        holder.price.text = "${product.price} ₸"
        holder.favorite.text = if (product.isFavorite) "♥" else "♡"

        holder.itemView.setOnClickListener {
            onClick(product)
        }

        holder.favorite.setOnClickListener {
            onFavorite(product)
        }
    }
}
