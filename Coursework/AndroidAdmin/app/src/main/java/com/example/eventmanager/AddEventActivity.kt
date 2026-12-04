package com.example.eventmanager

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import java.util.Calendar
import java.util.Locale

class AddEventActivity : ComponentActivity() {
    private lateinit var vm: EventViewModel
    private lateinit var name: EditText; private lateinit var date: TextView
    private lateinit var location: EditText; private lateinit var organiser: EditText
    private lateinit var description: EditText; private lateinit var email: EditText; private lateinit var phone: EditText
    private lateinit var type: Spinner
    private lateinit var status: Spinner
    private var eventDate = ""; private var editingId = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_add_event); SystemBarInsets.apply(this)
        vm=ViewModelProvider.create(this)[EventViewModel::class.java]
        name=findViewById(R.id.eventNameInput); date=findViewById(R.id.eventDateValue)
        location=findViewById(R.id.eventLocationInput); organiser=findViewById(R.id.eventOrganiserInput)
        type=findViewById(R.id.eventTypeSpinner)
        status=findViewById(R.id.eventStatusSpinner)
        description=findViewById(R.id.eventDescriptionInput); email=findViewById(R.id.contactEmailInput); phone=findViewById(R.id.contactPhoneInput)
        val opts=listOf(EventTypes.PLACEHOLDER)+EventTypes.allowed
        type.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,opts)
        status.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,EventStatuses.allowed)
        findViewById<View>(R.id.eventDateValue).setOnClickListener { pickDate() }
        findViewById<Button>(R.id.chooseDateButton).setOnClickListener { pickDate() }

        // The top "BACK TO EVENTS" label is a TextView in activity_add_event.xml.
        // It must have an explicit click listener to return to the Dashboard.
        findViewById<TextView>(R.id.backText).apply {
            isClickable = true
            isFocusable = true
            contentDescription = "Back to Events"
            setOnClickListener { finish() }
        }

        editingId=intent.getLongExtra(EXTRA_ID,0L)
        if(editingId!=0L) loadIntentValues()
        findViewById<Button>(R.id.saveEventButton).setOnClickListener { validateThenConfirm() }
        findViewById<Button>(R.id.cancelButton).setOnClickListener { finish() }
    }
    private fun loadIntentValues() {
        name.setText(intent.getStringExtra("name")); eventDate=intent.getStringExtra("date").orEmpty(); date.text=eventDate
        location.setText(intent.getStringExtra("location")); organiser.setText(intent.getStringExtra("organiser"))
        description.setText(intent.getStringExtra("description")); email.setText(intent.getStringExtra("email")); phone.setText(intent.getStringExtra("phone"))
        val t=intent.getStringExtra("type"); type.setSelection((listOf(EventTypes.PLACEHOLDER)+EventTypes.allowed).indexOf(t).coerceAtLeast(0))
        val s=intent.getStringExtra("status") ?: EventStatuses.UPCOMING
        status.setSelection(EventStatuses.allowed.indexOf(s).coerceAtLeast(0))
    }
    private fun pickDate() {
        val c=Calendar.getInstance()
        DatePickerDialog(this,{_,y,m,d-> eventDate=String.format(Locale.UK,"%02d/%02d/%04d",d,m+1,y); date.text=eventDate },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show()
    }
    private fun validateThenConfirm() {
        val n=name.text.toString().trim(); val dt=eventDate; val loc=location.text.toString().trim(); val org=organiser.text.toString().trim()
        val t=if(type.selectedItemPosition>0) type.selectedItem.toString() else ""
        val st=status.selectedItem?.toString().orEmpty()
        val em=email.text.toString().trim(); val ph=phone.text.toString().trim()
        val result=EventValidator.validate(n,dt,loc,org,t,em,ph,st)
        if(!result.isValid) { showError(result); return }
        vm.checkDuplicate(n,dt,editingId) { duplicate ->
            if(duplicate) { name.error="An event with this name and date already exists."; return@checkDuplicate }
            val summary = listOf(
                "Event: $n",
                "Date: $dt",
                "Location: $loc",
                "Organiser: $org",
                "Type: $t",
                "Status: $st",
                "Description: ${description.text}",
                "Email: ${em.ifBlank { "Not provided" }}",
                "Phone: ${ph.ifBlank { "Not provided" }}"
            ).joinToString("\n")
            AlertDialog.Builder(this).setTitle("Confirm event details").setMessage(summary)
                .setNegativeButton("Go back and edit",null)
                .setPositiveButton("Confirm and save") { _,_->
                    val current=intent.getStringExtra("cloudId")
                    val event=EventEntity(id=editingId,cloudId=current ?: java.util.UUID.randomUUID().toString(),name=n,date=dt,location=loc,organiser=org,type=t,
                        description=description.text.toString().trim().ifBlank { null },contactEmail=em.ifBlank { null },contactPhone=ph.ifBlank { null },status=st)
                    if(editingId==0L) vm.insertEvent(event) { _,err -> if(err==null) {Toast.makeText(this,"Event saved",Toast.LENGTH_SHORT).show();finish()} else Toast.makeText(this,err.message,Toast.LENGTH_LONG).show() }
                    else vm.updateEvent(event) { rows, error ->
                        if (error == null && rows > 0) {
                            Toast.makeText(this, "Event updated", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this, error?.message ?: "The event could not be updated.", Toast.LENGTH_LONG).show()
                        }
                    }
                }.show()
        }
    }
    private fun showError(r:ValidationResult) { when(r.field) {"name"->name.error=r.message;"location"->location.error=r.message;"organiser"->organiser.error=r.message;"email"->email.error=r.message;"phone"->phone.error=r.message;"date"->Toast.makeText(this,r.message,Toast.LENGTH_LONG).show();"type","status"->Toast.makeText(this,r.message,Toast.LENGTH_LONG).show()} }
    companion object { const val EXTRA_ID="event_id" }
}
