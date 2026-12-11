package com.cscorner.taskmenager.persentation.comon.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cscorner.taskmenager.data.local.entity.Team
import com.cscorner.taskmenager.databinding.ActivityItemTeamBinding

class TeamAdapter(
    private val onTeamClick: (Team) -> Unit
) : RecyclerView.Adapter<TeamAdapter.TeamViewHolder>() {

    private var teams = emptyList<Team>()


    fun submitList(newTeams: List<Team>) {

        teams = newTeams

        notifyDataSetChanged()
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TeamViewHolder {

        val binding =
            ActivityItemTeamBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

        return TeamViewHolder(binding)
    }


    override fun onBindViewHolder(
        holder: TeamViewHolder,
        position: Int
    ) {

        holder.bind(teams[position])
    }


    override fun getItemCount(): Int {

        return teams.size
    }


    inner class TeamViewHolder(
        private val binding: ActivityItemTeamBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(team: Team) {

            binding.tvTeamName.text =
                team.teamName

            binding.tvDescription.text =
                team.teamDescription

            binding.tvCreatedDate.text =
                "Team ID: ${team.id}"


            binding.root.setOnClickListener {

                onTeamClick(team)
            }
        }
    }
}