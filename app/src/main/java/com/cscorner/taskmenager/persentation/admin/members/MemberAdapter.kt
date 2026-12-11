package com.cscorner.taskmenager.persentation.admin.members


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cscorner.taskmenager.data.local.entity.User
import com.cscorner.taskmenager.databinding.ItemMemberBinding


class MemberAdapter(
    private val onMemberClick: (User) -> Unit,
    private val onMoreClick: (User) -> Unit
) : RecyclerView.Adapter<MemberAdapter.MemberViewHolder>() {

    private var members =
        emptyList<User>()


    fun submitList(
        newMembers: List<User>
    ) {

        members = newMembers

        notifyDataSetChanged()
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MemberViewHolder {

        val binding =
            ItemMemberBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ),
                parent,
                false
            )

        return MemberViewHolder(binding)
    }


    override fun onBindViewHolder(
        holder: MemberViewHolder,
        position: Int
    ) {

        holder.bind(
            members[position]
        )
    }


    override fun getItemCount(): Int {

        return members.size
    }


    inner class MemberViewHolder(
        private val binding: ItemMemberBinding
    ) : RecyclerView.ViewHolder(
        binding.root
    ) {

        fun bind(user: User) {

            binding.tvMemberName.text =
                user.name

            binding.tvMemberEmail.text =
                user.email

            binding.tvMemberRole.text =
                user.role


            binding.tvAvatar.text =
                user.name
                    .firstOrNull()
                    ?.uppercase()
                    ?: "U"


            binding.root.setOnClickListener {

                onMemberClick(user)
            }


            binding.btnMore.setOnClickListener {

                onMoreClick(user)
            }
        }
    }
}