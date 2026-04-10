package com.example.poultryapp.util

import android.content.Context
import com.example.poultryapp.data.LoadingSessionEntity
import com.example.poultryapp.data.UserEntity
import com.example.poultryapp.data.VehicleEntity
import com.example.poultryapp.data.WeightEntryEntity
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.AreaBreak
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {
    private val sdfFull = SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.getDefault())
    private val sdfFile = SimpleDateFormat("yyyy_MM_dd_HH_mm", Locale.getDefault())

    fun generateSessionReport(
        context: Context,
        user: UserEntity?,
        session: LoadingSessionEntity,
        vehicleData: List<Pair<VehicleEntity, List<WeightEntryEntity>>>
    ): File? {
        return try {
            val reportsDir = File(context.cacheDir, "reports")
            if (!reportsDir.exists()) reportsDir.mkdirs()
            
            val fileName = "session_report_${sdfFile.format(Date())}.pdf"
            val file = File(reportsDir, fileName)
            
            val writer = PdfWriter(file)
            val pdf = PdfDocument(writer)
            val document = Document(pdf)

            addSessionContent(document, user, session, vehicleData)

            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun generateCombinedReport(
        context: Context,
        user: UserEntity?,
        sessionsData: List<Pair<LoadingSessionEntity, List<Pair<VehicleEntity, List<WeightEntryEntity>>>>>
    ): File? {
        return try {
            val reportsDir = File(context.cacheDir, "reports")
            if (!reportsDir.exists()) reportsDir.mkdirs()
            
            val fileName = "combined_report_${sdfFile.format(Date())}.pdf"
            val file = File(reportsDir, fileName)
            
            val writer = PdfWriter(file)
            val pdf = PdfDocument(writer)
            val document = Document(pdf)

            val farmName = user?.farmName ?: "Poultry Farm"
            document.add(Paragraph(farmName).setBold().setFontSize(22f).setTextAlignment(TextAlignment.CENTER))
            document.add(Paragraph("Multi-Session Combined Report").setFontSize(16f).setTextAlignment(TextAlignment.CENTER))
            document.add(Paragraph("Generated on: ${sdfFull.format(Date())}").setTextAlignment(TextAlignment.CENTER))
            
            // Grand Totals
            val totalSessions = sessionsData.size
            val totalVehicles = sessionsData.sumOf { it.first.totalVehicles }
            val totalBirds = sessionsData.sumOf { it.first.totalBirds }
            val totalWeight = sessionsData.sumOf { it.first.totalWeight }

            document.add(Paragraph("\n--- GRAND TOTALS ---").setBold().setFontSize(14f))
            document.add(Paragraph("Total Sessions: $totalSessions"))
            document.add(Paragraph("Total Vehicles: $totalVehicles"))
            document.add(Paragraph("Total Birds: $totalBirds"))
            document.add(Paragraph("Total Weight: ${String.format("%.2f", totalWeight)} kg"))
            
            document.add(Paragraph("\n--- SESSION BREAKDOWN ---").setBold().setFontSize(14f))
            val summaryTable = Table(floatArrayOf(2f, 1f, 1f, 2f)).useAllAvailableWidth()
            summaryTable.addHeaderCell("Date")
            summaryTable.addHeaderCell("Vehicles")
            summaryTable.addHeaderCell("Birds")
            summaryTable.addHeaderCell("Weight (kg)")

            sessionsData.forEach { (session, _) ->
                summaryTable.addCell(session.sessionDate)
                summaryTable.addCell(session.totalVehicles.toString())
                summaryTable.addCell(session.totalBirds.toString())
                summaryTable.addCell(String.format("%.2f", session.totalWeight))
            }
            document.add(summaryTable)

            // Add detailed pages for each session
            sessionsData.forEach { (session, vehicleData) ->
                document.add(AreaBreak())
                addSessionContent(document, user, session, vehicleData)
            }

            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun addSessionContent(
        document: Document,
        user: UserEntity?,
        session: LoadingSessionEntity,
        vehicleData: List<Pair<VehicleEntity, List<WeightEntryEntity>>>
    ) {
        val farmName = user?.farmName ?: "Poultry Farm"
        document.add(Paragraph(farmName).setBold().setFontSize(20f).setTextAlignment(TextAlignment.CENTER))
        document.add(Paragraph("Loading Session Report").setFontSize(14f).setTextAlignment(TextAlignment.CENTER))
        
        document.add(Paragraph("Session Date: ${session.sessionDate}"))
        document.add(Paragraph("Start Time: ${sdfFull.format(Date(session.startTime))}"))
        session.endTime?.let { document.add(Paragraph("End Time: ${sdfFull.format(Date(it))}")) }
        
        document.add(Paragraph("\nVehicles Details:").setBold())
        
        vehicleData.forEach { (vehicle, entries) ->
            document.add(Paragraph("\n${vehicle.vehicleTitle} - ${vehicle.vehicleNumber}").setBold())
            document.add(Paragraph("Birds Per Load: ${vehicle.birdsPerLoad} | Entries: ${vehicle.totalEntries} | Total Birds: ${vehicle.totalBirds}"))
            
            val table = Table(floatArrayOf(1f, 2f, 2f)).useAllAvailableWidth()
            table.addHeaderCell("Serial No")
            table.addHeaderCell("Weight (kg)")
            table.addHeaderCell("Average")

            entries.forEach { entry ->
                table.addCell(entry.serialNo.toString())
                table.addCell(String.format("%.2f", entry.weightKg))
                table.addCell(String.format("%.2f", entry.averageWeight))
            }
            document.add(table)
            
            document.add(Paragraph("Vehicle Total: ${String.format("%.2f", vehicle.totalWeight)} kg | Avg: ${String.format("%.2f", vehicle.overallAverage)}"))
        }

        document.add(Paragraph("\nSession Summary:").setBold())
        document.add(Paragraph("Total Vehicles: ${session.totalVehicles}"))
        document.add(Paragraph("Total Birds: ${session.totalBirds}"))
        document.add(Paragraph("Total Weight: ${String.format("%.2f", session.totalWeight)} kg"))
    }
}
