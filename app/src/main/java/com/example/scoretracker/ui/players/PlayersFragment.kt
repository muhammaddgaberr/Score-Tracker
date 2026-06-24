package com.example.scoretracker.ui.players

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.example.scoretracker.R
import com.example.scoretracker.databinding.DialogPlayerBinding
import com.example.scoretracker.databinding.FragmentPlayersBinding
import com.example.scoretracker.domain.model.Player
import com.example.scoretracker.ui.util.ImageHelper
import com.example.scoretracker.ui.util.PermissionHelper
import com.example.scoretracker.ui.util.loadPlayerPhotoSquare
import com.example.scoretracker.ui.util.playersViewModel

class PlayersFragment : Fragment() {

    private var _binding: FragmentPlayersBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlayersViewModel by lazy { playersViewModel() }
    private lateinit var playersAdapter: PlayersAdapter

    // ── State ─────────────────────────────────────────────────────────────────
    private var editingPlayer: Player? = null
    private var savedPhotoPath: String? = null   // internal storage path after copy
    private var bottomSheetBinding: DialogPlayerBinding? = null

    // ── Photo picker ──────────────────────────────────────────────────────────
    private val permissionHelper = PermissionHelper(this) { granted ->
        if (granted) pickPhotoLauncher.launch("image/*")
    }

    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri ?: return@registerForActivityResult
        // Copy to internal storage immediately so the path is safe to store in DB
        val path = ImageHelper.saveToInternal(requireContext(), uri)
        savedPhotoPath = path
        // Show preview in the open dialog
        bottomSheetBinding?.imgDialogAvatar?.setImageURI(Uri.parse(path ?: return@registerForActivityResult))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlayersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    // ── RecyclerView ──────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        playersAdapter = PlayersAdapter(
            onEdit   = { player -> openPlayerDialog(player) },
            onDelete = { player ->
                // Also clean up the stored photo
                ImageHelper.deleteFromInternal(player.photoUri)
                viewModel.deletePlayer(player)
            }
        )
        binding.rvPlayers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = playersAdapter
        }
    }

    // ── FAB ───────────────────────────────────────────────────────────────────

    private fun setupFab() {
        binding.fabAddPlayer.setOnClickListener { openPlayerDialog(null) }
    }

    // ── Add / Edit Bottom Sheet ───────────────────────────────────────────────

    private fun openPlayerDialog(player: Player?) {
        editingPlayer  = player
        savedPhotoPath = null

        val dialog = BottomSheetDialog(
            requireContext(),
            R.style.ThemeOverlay_ScoreTracker_BottomSheet
        )
        val db = DialogPlayerBinding.inflate(layoutInflater)
        bottomSheetBinding = db

        // ── Populate if editing ────────────────────────────────────────────────
        db.tvDialogTitle.setText(
            if (player == null) R.string.dialog_add_player_title
            else                R.string.dialog_edit_player_title
        )
        player?.let {
            db.etPlayerName.setText(it.name)
            db.imgDialogAvatar.loadPlayerPhotoSquare(it.photoUri, it.name, it.avatarColorIndex)
        }

        // ── Photo button ───────────────────────────────────────────────────────
        db.btnPickPhoto.setOnClickListener {
            permissionHelper.requestIfNeeded(this)
        }

        // ── Cancel ─────────────────────────────────────────────────────────────
        db.btnDialogCancel.setOnClickListener { dialog.dismiss() }

        // ── Save ───────────────────────────────────────────────────────────────
        db.btnDialogSave.setOnClickListener {
            val name = db.etPlayerName.text?.toString()?.trim()
            if (name.isNullOrEmpty()) {
                db.tilPlayerName.error = getString(R.string.error_name_required)
                return@setOnClickListener
            }
            db.tilPlayerName.error = null

            if (player == null) {
                viewModel.addPlayer(name, savedPhotoPath)
            } else {
                // If a new photo was picked, delete the old one
                if (savedPhotoPath != null && player.photoUri != null) {
                    ImageHelper.deleteFromInternal(player.photoUri)
                }
                viewModel.updatePlayer(
                    player    = player.copy(name = name),
                    newPhotoUri = savedPhotoPath
                )
            }
            dialog.dismiss()
        }

        dialog.setContentView(db.root)
        dialog.show()
    }

    // ── Observe ───────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.players.observe(viewLifecycleOwner) { players ->
            playersAdapter.submitList(players)
            binding.tvEmptyPlayers.isVisible = players.isEmpty()
            binding.rvPlayers.isVisible      = players.isNotEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        bottomSheetBinding = null
        _binding = null
    }
}
