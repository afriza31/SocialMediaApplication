package com.example.socialmediaapplication

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.socialmediaapplication.databinding.ActivityMainBinding
import com.example.socialmediaapplication.databinding.DialogPostBinding
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private val executors = AppExecutor()
    private val db by lazy { AppDatabase.get(this) }
    private val dao by lazy { db.postDao() }

    private lateinit var postAdapter: PostAdapter

    private var currentDialog: DialogPostBinding? = null
    private var pickedUri: String = ""

    private val pickImage = registerForActivityResult(GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val path = ImageStore.copyToAppFiles(this, uri)
                pickedUri = path
                currentDialog?.ivPreview?.apply {
                    setImageURI(Uri.fromFile(File(path)))
                    alpha = 1f
                }
            }.onFailure {
                toast("Gagal memuat gambar: ${it.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        // STORY (dummy)
        b.rvStory.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = StoryAdapter(
                listOf(
                    Story("Afriza", R.drawable.ic_avatar1),
                    Story("Juanda", R.drawable.ic_avatar2),
                    Story("Abil",   R.drawable.ic_avatar3),
                    Story("Rizki",  R.drawable.ic_avatar2),
                    Story("ame",    R.drawable.ic_avatar3),
                    Story("Sal",    R.drawable.ic_avatar1),
                    Story("arif",   R.drawable.ic_avatar3),
                    Story("bunga",  R.drawable.ic_avatar2),
                    Story("candra", R.drawable.ic_avatar1),
                    Story("Abel",   R.drawable.ic_avatar3),
                )
            )
        }


        postAdapter = PostAdapter(
            initial = emptyList(),
            onEdit = { showPostDialog(it) },
            onDelete = { p ->
                executors.diskIO.execute {
                    ImageStore.deleteByPath(p.imageUri)
                    dao.delete(p)
                    if (dao.getCount() == 0) dao.resetSequence()
                    executors.mainThread.execute { toast("Post ${p.username} dihapus") }
                }
            }
        )

        b.rvPost.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
            setHasFixedSize(true)
        }

        dao.getAll().observe(this) { list -> postAdapter.submit(list) }

        b.fabAdd.setOnClickListener { showPostDialog(modeEdit = null) }
    }

    private fun showPostDialog(modeEdit: Post?) {
        val d = DialogPostBinding.inflate(layoutInflater)
        currentDialog = d
        pickedUri = ""

        val dialog = android.app.AlertDialog.Builder(this)
            .setView(d.root)
            .setCancelable(true)
            .create()

        dialog.setOnDismissListener { currentDialog = null }

        if (modeEdit != null) {
            d.tvTitle.text = "Edit Post"
            d.btnSave.text = "Simpan"
            d.etUsername.setText(modeEdit.username)
            d.etCaption.setText(modeEdit.caption)

            d.ivPreview.setImageDrawable(null)
            d.ivPreview.alpha = 0f
            pickedUri = ""

            if (!modeEdit.imageUri.isNullOrBlank()) {
                val f = File(modeEdit.imageUri)
                if (f.exists()) {
                    d.ivPreview.setImageURI(Uri.fromFile(f))
                    d.ivPreview.alpha = 1f
                    pickedUri = modeEdit.imageUri
                }
            } else if (modeEdit.imageRes != null) {
                d.ivPreview.setImageResource(modeEdit.imageRes)
                d.ivPreview.alpha = 1f
            }
        } else {
            d.tvTitle.text = "Tambah Post Baru"
            d.btnSave.text = "Simpan"
            d.ivPreview.setImageDrawable(null)
            d.ivPreview.alpha = 0f
        }

        d.btnPickImage.setOnClickListener { pickImage.launch("image/*") }

        d.btnSave.setOnClickListener {
            val user = d.etUsername.text.toString().trim()
            val cap  = d.etCaption.text.toString().trim()
            val imgPath = pickedUri

            // validasi
            if (user.isEmpty() && cap.isEmpty() && imgPath.isEmpty()) { toast("Isi semua kolom dulu"); return@setOnClickListener }
            if (user.isEmpty()) { toast("Username tidak boleh kosong"); d.etUsername.requestFocus(); return@setOnClickListener }
            if (cap.isEmpty())  { toast("Caption tidak boleh kosong"); d.etCaption.requestFocus(); return@setOnClickListener }
            if (modeEdit == null && imgPath.isEmpty()) { toast("Pilih gambar terlebih dahulu"); return@setOnClickListener }

            executors.diskIO.execute {
                if (modeEdit == null) {
                    dao.insert(Post(username = user, caption = cap, imageUri = imgPath))
                    executors.mainThread.execute { toast("Post tersimpan"); dialog.dismiss() }
                } else {
                    // bila user pilih gambar baru → hapus file lama
                    if (imgPath.isNotBlank() && imgPath != modeEdit.imageUri) {
                        ImageStore.deleteByPath(modeEdit.imageUri)
                    }
                    val upd = modeEdit.copy(
                        username = user,
                        caption  = cap,
                        imageUri = if (imgPath.isBlank()) modeEdit.imageUri else imgPath,
                        imageRes = null
                    )
                    dao.update(upd)
                    executors.mainThread.execute { toast("Post diperbarui"); dialog.dismiss() }
                }
            }
        }

        dialog.show()
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
