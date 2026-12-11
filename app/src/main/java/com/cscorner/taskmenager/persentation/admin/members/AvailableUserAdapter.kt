
package com.cscorner.taskmenager.persentation.admin.members

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.databinding.ItemAvailableUserBinding

class AvailableUserAdapter(
    private val onUserSelected: (User) -> Unit
) : RecyclerView.Adapter<AvailableUserAdapter.UserViewHolder>() {

    private var users = emptyList<User>()

    fun submitList(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): UserViewHolder {

        val binding = ItemAvailableUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: UserViewHolder,
        position: Int
    ) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size

    inner class UserViewHolder(
        private val binding: ItemAvailableUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: User) {

            binding.tvName.text = user.name
            binding.tvEmail.text = user.email

            binding.checkUser.setOnCheckedChangeListener(null)
            binding.checkUser.isChecked = false

            binding.checkUser.setOnCheckedChangeListener { _, checked ->
                if (checked) {
                    onUserSelected(user)
                }
            }

            binding.root.setOnClickListener {
                binding.checkUser.isChecked =
                    !binding.checkUser.isChecked
            }
        }
    }
}
