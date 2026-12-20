package net.tjado.usbgadget

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

/** Touch keyboard for the active USB HID gadget. */
class KeyboardFragment : Fragment() {
    private lateinit var gadgets: GadgetViewModel
    private var typer: KeyboardTyper? = null
    private var typerNode: String? = null
    private lateinit var status: TextView
    private lateinit var keys: LinearLayout
    private var shift = false
    private var ctrl = false
    private var alt = false

    override fun onCreateView(inflater: android.view.LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        gadgets = ViewModelProvider(requireActivity()).get(GadgetViewModel::class.java)
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(18, 22, 30))
        }
        status = TextView(requireContext()).apply {
            text = "Buscando teclado USB…"
            setTextColor(Color.LTGRAY)
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(10))
        }
        root.addView(status)
        val input = EditText(requireContext()).apply {
            hint = "Escribí acá y tocá Enviar"
            setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
            setSingleLine(false); minLines = 2; maxLines = 3
            setBackgroundColor(Color.rgb(35, 42, 54))
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        root.addView(input, LinearLayout.LayoutParams(-1, dp(76)))
        val sendRow = LinearLayout(requireContext()).apply { gravity = Gravity.END }
        sendRow.addView(makeButton("Enviar", true) {
            val node = currentNode()
            if (node == null) status.text = "Activá primero la función Keyboard en Gadgets."
            else sendText(node, input.text.toString())
        })
        root.addView(sendRow)

        val scroll = ScrollView(requireContext())
        keys = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(8), 0, 0) }
        scroll.addView(keys)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        buildKeyboard()
        gadgets.gadgets.observe(viewLifecycleOwner) { updateStatus() }
        root.post { gadgets.updateGadgetData() }
        return root
    }

    private fun buildKeyboard() {
        keys.removeAllViews()
        addRow(listOf("1","2","3","4","5","6","7","8","9","0"), intArrayOf(0x1e,0x1f,0x20,0x21,0x22,0x23,0x24,0x25,0x26,0x27))
        addRow(listOf("Q","W","E","R","T","Y","U","I","O","P"), intArrayOf(0x14,0x1a,0x08,0x15,0x17,0x1c,0x18,0x0c,0x12,0x13))
        addRow(listOf("A","S","D","F","G","H","J","K","L","Ñ"), intArrayOf(0x04,0x16,0x07,0x09,0x0a,0x0b,0x0d,0x0e,0x0f,0x33))
        addRow(listOf("⇧","Z","X","C","V","B","N","M","⌫"), intArrayOf(-1,0x1d,0x1b,0x06,0x19,0x05,0x11,0x10,0x2a))
        val row = LinearLayout(requireContext()).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        row.addView(makeButton("Ctrl", false) { ctrl = !ctrl; status.text = if (ctrl) "Ctrl activado" else "Ctrl desactivado" }, weight())
        row.addView(makeButton("Tab", false) { sendUsage(0x2b) }, weight())
        row.addView(makeButton("Espacio", false) { sendUsage(0x2c) }, LinearLayout.LayoutParams(0, dp(48), 3f))
        row.addView(makeButton("↵", false) { sendUsage(0x28) }, weight())
        row.addView(makeButton("Alt", false) { alt = !alt; status.text = if (alt) "Alt activado" else "Alt desactivado" }, weight())
        keys.addView(row)
    }

    private fun addRow(labels: List<String>, usages: IntArray) {
        val row = LinearLayout(requireContext()).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        labels.forEachIndexed { index, label ->
            row.addView(makeButton(label, false) {
                if (usages[index] == -1) { shift = !shift; status.text = if (shift) "Mayúsculas activadas" else "Mayúsculas desactivadas" }
                else sendUsage(usages[index], if (shift || caps) 0x02 else 0)
            }, weight())
        }
        keys.addView(row)
    }

    private fun makeButton(label: String, accent: Boolean, action: () -> Unit) = Button(requireContext()).apply {
        text = label; isAllCaps = false; textSize = 13f
        setTextColor(Color.WHITE)
        setBackgroundTintList(android.content.res.ColorStateList.valueOf(if (accent) Color.rgb(35,145,115) else Color.rgb(48,59,76)))
        setOnClickListener { action() }
    }
    private fun weight() = LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) }
    private fun currentNode(): String? = gadgets.gadgets.value.orEmpty().firstNotNullOfOrNull { it.activeKeyboardNode }
    private fun updateStatus() {
        val node = currentNode()
        status.text = if (node == null) "Teclado USB no activo · Configuralo en la pestaña Gadgets" else "Conectado · $node"
        status.setTextColor(if (node == null) Color.rgb(255,190,90) else Color.rgb(100,220,160))
        if (node != typerNode) { typer?.close(); typerNode = node; typer = node?.let { KeyboardTyper(it) { activity?.runOnUiThread { status.text = "Error al escribir por USB HID" } } } }
    }
    private fun sendUsage(usage: Int, modifier: Int = 0) {
        val modifiers = modifier or (if (shift) 0x02 else 0) or (if (ctrl) 0x01 else 0) or (if (alt) 0x04 else 0)
        typer?.send(listOf(byteArrayOf(modifiers.toByte(),0,usage.toByte(),0,0,0,0,0), ByteArray(8)))
        if (shift) shift = false
    }
    private fun sendText(node: String, text: String) {
        val reports = KeyboardTest.reportsFor(text)
        if (reports.isEmpty()) { status.text = "No hay caracteres compatibles con el mapa US."; return }
        updateStatus(); typer?.send(reports)
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    override fun onDestroyView() { typer?.close(); typer = null; typerNode = null; super.onDestroyView() }
}
