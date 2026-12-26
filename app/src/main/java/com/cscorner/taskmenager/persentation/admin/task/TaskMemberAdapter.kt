package com.cscorner.taskmenager.persentation.admin.task


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.databinding.ItemTaskMemberBinding


class TaskMemberAdapter(
    private val onSelectionChanged:
        (User, Boolean) -> Unit
) : RecyclerView.Adapter<TaskMemberAdapter.ViewHolder>() {

    private var users =
        emptyList<User>()

    private val selectedIds =
        mutableSetOf<Int>()


    fun submitList(
        newUsers: List<User>
    ) {

        users = newUsers

        val validIds = newUsers.map { it.id }.toSet()
        selectedIds.retainAll(validIds)

        notifyDataSetChanged()
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val binding =
            ItemTaskMemberBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ),
                parent,
                false
            )

        return ViewHolder(binding)
    }


    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        holder.bind(
            users[position]
        )
    }


    override fun getItemCount(): Int =
        users.size


    inner class ViewHolder(
        private val binding:
        ItemTaskMemberBinding
    ) : RecyclerView.ViewHolder(
        binding.root
    ) {

        fun bind(user: User) {

            binding.tvName.text =
                user.name

            binding.tvEmail.text =
                user.email


            binding.checkMember
                .setOnCheckedChangeListener(
                    null
                )


            binding.checkMember.isChecked =
                selectedIds.contains(user.id)


            binding.checkMember
                .setOnCheckedChangeListener {
                        _,
                        checked ->

                    if (checked) {
                        selectedIds.add(user.id)
                    } else {
                        selectedIds.remove(user.id)
                    }

                    onSelectionChanged(
                        user,
                        checked
                    )
                }


            binding.root.setOnClickListener {

                binding.checkMember.isChecked =
                    !binding.checkMember.isChecked
            }
        }
    }
}