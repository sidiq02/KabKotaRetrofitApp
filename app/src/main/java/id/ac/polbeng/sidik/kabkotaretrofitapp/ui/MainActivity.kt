package id.ac.polbeng.sidik.kabkotaretrofitapp.ui

import android.os.Bundle
import com.google.gson.Gson
import android.util.Log
import android.view.View
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import id.ac.polbeng.sidik.kabkotaretrofitapp.adapter.KabKotaAdapter
import id.ac.polbeng.sidik.kabkotaretrofitapp.model.KabKotaItem
import id.ac.polbeng.sidik.kabkotaretrofitapp.response.KabKotaResponse
import id.ac.polbeng.sidik.kabkotaretrofitapp.retrofit.ApiConfig
import id.ac.polbeng.sidik.kabkotaretrofitapp.databinding.ActivityMainBinding
import id.ac.polbeng.sidik.kabkotaretrofitapp.helpers.Config
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        val layoutManager = LinearLayoutManager(this)
        binding.rvKabKota.layoutManager = layoutManager
        val itemDecoration = DividerItemDecoration(this,
            layoutManager.orientation)
        binding.rvKabKota.addItemDecoration(itemDecoration)

        getKabKotaList()
    }

    private fun getKabKotaList() {
        showLoading(true)
        val client = ApiConfig.getApiService().getListUsers()
        client.enqueue(object : Callback<KabKotaResponse> {
            override fun onResponse(
                call: Call<KabKotaResponse>,
                response: Response<KabKotaResponse>
            ) {
                showLoading(false)
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (responseBody != null) {
                        setKabKotaData(responseBody.data)
                    }
                } else {
                    Log.e(TAG, "onFailure: ${response.message()}")
                }
            }
            override fun onFailure(call: Call<KabKotaResponse>, t:
            Throwable) {
                showLoading(false)
                Log.e(TAG, "onFailure: ${t.message}")
            }
        })
    }

    private fun setKabKotaData(kabKota: List<KabKotaItem>) {
        val adapter = KabKotaAdapter()
        adapter.submitList(kabKota)
        binding.rvKabKota.adapter = adapter
        adapter.setOnItemClickCallback(object :
            KabKotaAdapter.OnItemClickCallback {
            override fun onItemClicked(data: KabKotaItem) {
                val json = Gson().toJson(data)
                val moveWithObjectIntent = Intent(this@MainActivity,
                    DetailKabKotaActivity::class.java)
                moveWithObjectIntent.putExtra(Config.EXTRA_KAB_KOTA, json)
                startActivity(moveWithObjectIntent)
            }
        })
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }
}