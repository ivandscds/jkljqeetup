package net.tjado.usbgadget

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPager2FragmentStateAdapter internal constructor(fragmentActivity: FragmentActivity) :
    FragmentStateAdapter(fragmentActivity) {
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> KeyboardFragment()
            1 -> OverviewFragment()
            2 -> DeviceInfoFragment()
            3 -> GadgetManagerFragment()
            4 -> ToolsFragment()
            else -> LogFragment()
        }
    }

    override fun getItemCount(): Int = 6
}