
package com.example.eventmanager

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import java.util.Calendar
import java.util.Locale

class SearchActivity:ComponentActivity(){
 private lateinit var vm:EventViewModel; private lateinit var eventQuery:EditText; private lateinit var sessionQuery:EditText; private lateinit var organiser:EditText; private lateinit var date:TextView
 private var selectedDate=""; private var active:LiveData<List<EventSummary>>?=null; private var activeObserver:Observer<List<EventSummary>>?=null; private var lastEvents:List<EventSummary> = emptyList(); private var lastSessions:List<SessionEntity> = emptyList()
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContentView(R.layout.activity_search);SystemBarInsets.apply(this);vm=ViewModelProvider.create(this)[EventViewModel::class.java]
  eventQuery=findViewById(R.id.searchEventQuery);sessionQuery=findViewById(R.id.searchSessionQuery);organiser=findViewById(R.id.searchOrganiser);date=findViewById(R.id.searchDateValue)
  findViewById<Button>(R.id.chooseSearchDate).setOnClickListener{val c=Calendar.getInstance();DatePickerDialog(this,{_,y,m,d->selectedDate=String.format(Locale.UK,"%02d/%02d/%04d",d,m+1,y);date.text=selectedDate},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show()}
  findViewById<Button>(R.id.applyAdvancedSearch).setOnClickListener{runAdvanced()}
  eventQuery.addTextChangedListener(watcher{runTextSearch()});sessionQuery.addTextChangedListener(watcher{searchSessions()})
  findViewById<ListView>(R.id.searchResults).setOnItemClickListener{_,_,pos,_-> if(pos in lastEvents.indices) openEvent(lastEvents[pos].event) }
  findViewById<ListView>(R.id.searchSessionResults).setOnItemClickListener { _, _, position, _ ->
   if (position in lastSessions.indices) showSessionDetails(lastSessions[position])
  }
  runTextSearch()
 }
 private fun watcher(onChange:()->Unit)=object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,st:Int,c:Int,a:Int){};override fun onTextChanged(s:CharSequence?,st:Int,b:Int,c:Int){onChange()};override fun afterTextChanged(s:Editable?) {}}
 private fun showEvents(items:List<EventSummary>){lastEvents=items;val rows=items.map{"${it.event.name} | ${it.event.date} | ${it.event.organiser} | ${it.sessionCount} sessions"};findViewById<ListView>(R.id.searchResults).adapter=ArrayAdapter(this,android.R.layout.simple_list_item_1,rows);findViewById<TextView>(R.id.searchEventCount).text="${items.size} matching events - tap a result for details"}
 private fun runTextSearch(){active?.let{src->activeObserver?.let(src::removeObserver)};active=vm.searchEvents(eventQuery.text.toString().trim());activeObserver=Observer{showEvents(it)};active!!.observe(this,activeObserver!!)}
 private fun runAdvanced(){active?.let{src->activeObserver?.let(src::removeObserver)};active=vm.advancedSearch(selectedDate,organiser.text.toString().trim());activeObserver=Observer{showEvents(it)};active!!.observe(this,activeObserver!!)}
 private fun searchSessions(){
  val q=sessionQuery.text.toString().trim()
  if(q.isBlank()){
   lastSessions=emptyList()
   findViewById<ListView>(R.id.searchSessionResults).adapter=ArrayAdapter(this,android.R.layout.simple_list_item_1,emptyList<String>())
   findViewById<TextView>(R.id.searchSessionCount).text="Enter a session name or description"
   return
  }
  vm.searchSessions(q){items->
   lastSessions=items
   val rows=items.map{"${it.name} | ${it.time} | ${it.type}"}
   findViewById<ListView>(R.id.searchSessionResults).adapter=ArrayAdapter(this,android.R.layout.simple_list_item_1,rows)
   findViewById<TextView>(R.id.searchSessionCount).text="${items.size} matching sessions - tap a result for details"
  }
 }
 private fun showSessionDetails(session:SessionEntity){
  val details=listOf(
   "Time: ${session.time}", "Type: ${session.type}",
   "Speaker: ${session.speaker ?: "Not provided"}",
   "Room: ${session.room ?: "Not provided"}",
   "Description: ${session.description ?: "Not provided"}"
  ).joinToString("\n")
  AlertDialog.Builder(this).setTitle(session.name).setMessage(details).setPositiveButton("Close",null).show()
 }
 private fun openEvent(e:EventEntity){startActivity(Intent(this,EventSessionsActivity::class.java).apply{putExtra("event_id",e.id);putExtra("event_name",e.name);putExtra("event_date",e.date);putExtra("event_location",e.location);putExtra("event_organiser",e.organiser);putExtra("event_type",e.type);putExtra("event_description",e.description);putExtra("event_cloud_id",e.cloudId)})}
}
