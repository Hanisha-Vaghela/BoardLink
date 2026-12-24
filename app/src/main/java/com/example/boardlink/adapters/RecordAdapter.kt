//package com.example.boardlink.adapters
//
//import android.content.Context
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ArrayAdapter
//import com.example.boardlink.databinding.ItemRecordBinding
//import com.example.boardlink.models.Record
//
//class RecordAdapter(context: Context, records: List<Record>) :
//    ArrayAdapter<Record>(context, 0, records) {
//
//    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
//        val binding = convertView?.tag as? ItemRecordBinding
//            ?: ItemRecordBinding.inflate(LayoutInflater.from(context), parent, false)
//                .also { it.root.tag = it }
//        val record = getItem(position)!!
//        binding.itemTitle.text = record.title
//        binding.itemSubtitle.text = record.subtitle
//        return binding.root
//    }
//}
