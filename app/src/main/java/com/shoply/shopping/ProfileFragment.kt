package com.shoply.shopping

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.shoply.shopping.R

class ProfileFragment : Fragment(R.layout.fragment_list) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.list_title).text = "Профиль"

        view.findViewById<RecyclerView>(
            R.id.items_list
        ).visibility = View.GONE

        view.findViewById<TextView>(R.id.empty_text).visibility = View.GONE

        val parent = view as LinearLayout

        val panel = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
        }

        parent.addView(
            panel,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        )

        val heading = TextView(requireContext()).apply {
            text = "Добро пожаловать в Shoply!"
            textSize = 21f
            setTextColor(resources.getColor(R.color.shoply_text, null))
        }

        val subtitle = TextView(requireContext()).apply {
            text = "Ваши покупки, избранное и заказы в одном месте."
            textSize = 14f
            setPadding(0, 8, 0, 18)
            setTextColor(resources.getColor(R.color.shoply_muted, null))
        }

        val ordersTitle = TextView(requireContext()).apply {
            text = "История заказов"
            textSize = 18f
            setPadding(0, 12, 0, 8)
            setTextColor(resources.getColor(R.color.shoply_text, null))
        }

        panel.addView(heading)
        panel.addView(subtitle)
        panel.addView(ordersTitle)

        val orders = (requireActivity() as MainActivity).database.getOrders()

        if (orders.isEmpty()) {
            panel.addView(
                TextView(requireContext()).apply {
                    text = "У вас пока нет заказов"
                    setTextColor(resources.getColor(R.color.shoply_muted, null))
                }
            )
        } else {
            orders.forEach { order ->
                panel.addView(
                    TextView(requireContext()).apply {
                        text = order
                        setPadding(0, 8, 0, 8)
                        setTextColor(resources.getColor(R.color.shoply_text, null))
                    }
                )
            }
        }

        val about = TextView(requireContext()).apply {
            text = "О приложении"
            textSize = 18f
            setPadding(0, 24, 0, 8)
            setTextColor(resources.getColor(R.color.shoply_text, null))
        }

        val info = TextView(requireContext()).apply {
            text = "Shoply — мобильный интернет-магазин.\n" +
                    "Версия: 1.0\n" +
                    "Авторы: Аманбаев Елнар, Косылханов Абылайхан."
            setTextColor(resources.getColor(R.color.shoply_muted, null))
        }

        panel.addView(about)
        panel.addView(info)
    }
}