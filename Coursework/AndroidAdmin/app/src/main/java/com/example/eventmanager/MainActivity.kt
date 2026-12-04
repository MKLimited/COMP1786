package com.example.eventmanager

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity:ComponentActivity() {
 private lateinit var vm:EventViewModel; private lateinit var adapter:EventAdapter
 private var activeSearch:androidx.lifecycle.LiveData<List<EventSummary>>?=null
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState);setContentView(R.layout.activity_main);SystemBarInsets.apply(this)
  vm=ViewModelProvider.create(this)[EventViewModel::class.java]
  val list=findViewById<RecyclerView>(R.id.eventsRecyclerView); list.layoutManager=LinearLayoutManager(this)
  adapter=EventAdapter({edit(it)},{confirmDelete(it)},{openSessions(it)});list.adapter=adapter
  vm.events.observe(this){render(it)}
  findViewById<Button>(R.id.addEventButton).setOnClickListener{startActivity(Intent(this,AddEventActivity::class.java))}
  findViewById<Button>(R.id.searchButton).setOnClickListener{startActivity(Intent(this,SearchActivity::class.java))}
  findViewById<Button>(R.id.syncButton).setOnClickListener{sync()}
  // Load existing cloud records into Room so the Admin dashboard is not limited to local events.
  loadCloudData()
 }
 private fun render(items:List<EventSummary>) { adapter.submitList(items);findViewById<TextView>(R.id.eventCountText).text="${items.size} events";findViewById<View>(R.id.emptyState).visibility=if(items.isEmpty()) View.VISIBLE else View.GONE }
 private fun edit(e:EventEntity){ startActivity(Intent(this,AddEventActivity::class.java).apply{putExtra(AddEventActivity.EXTRA_ID,e.id);putExtra("cloudId",e.cloudId);putExtra("name",e.name);putExtra("date",e.date);putExtra("location",e.location);putExtra("organiser",e.organiser);putExtra("type",e.type);putExtra("status",e.status);putExtra("description",e.description);putExtra("email",e.contactEmail);putExtra("phone",e.contactPhone)}) }
 private fun openSessions(e:EventEntity){startActivity(Intent(this,EventSessionsActivity::class.java).apply{putExtra("event_id",e.id);putExtra("event_name",e.name);putExtra("event_date",e.date);putExtra("event_location",e.location);putExtra("event_organiser",e.organiser);putExtra("event_type",e.type);putExtra("event_description",e.description);putExtra("event_cloud_id",e.cloudId)})}
 private fun confirmDelete(e:EventEntity){
  AlertDialog.Builder(this)
   .setTitle("Delete event?")
   .setMessage("Delete '${e.name}' and all its sessions?")
   .setNegativeButton("Cancel", null)
   .setPositiveButton("Delete") { _, _ ->
    vm.deleteEvent(e) { rows, error ->
     if (error == null && rows > 0) Toast.makeText(this, "Event and related sessions deleted", Toast.LENGTH_SHORT).show()
     else Toast.makeText(this, error?.message ?: "The event could not be deleted.", Toast.LENGTH_LONG).show()
    }
   }
   .show()
 }
 private fun sync(){ val app=application as EventManagerApplication; SupabaseSyncClient.uploadAll(this,app.database){ok,msg->runOnUiThread{Toast.makeText(this,msg,Toast.LENGTH_LONG).show()}} }
 private fun loadCloudData(){
  val app=application as EventManagerApplication
  SupabaseSyncClient.downloadAll(this,app.database){ok,msg->
   runOnUiThread {
    if(!ok) Toast.makeText(this,msg,Toast.LENGTH_LONG).show()
    else if(msg.startsWith("Loaded 0 events")) Toast.makeText(this,"Supabase is connected, but there are no cloud events yet.",Toast.LENGTH_SHORT).show()
   }
  }
 }
}
