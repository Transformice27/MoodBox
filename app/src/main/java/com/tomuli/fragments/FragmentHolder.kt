@file:Suppress("DEPRECATION")

package com.tomuli.fragments

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentPagerAdapter
import androidx.lifecycle.ViewModelProvider
import com.tomuli.R
import com.tomuli.activities.Shaft
import com.tomuli.databinding.FragmentHolderBinding

import com.tomuli.utils.MyOnTabSelectedListener
import com.tomuli.utils.Params
import com.tomuli.viewmodel.UserViewModel

class FragmentHolder : BaseFragment<FragmentHolderBinding>() {

    private lateinit var mUserViewModel: UserViewModel

    companion object {
        @JvmStatic
        fun newInstance(): FragmentHolder {
            return FragmentHolder()
        }
    }

    override fun initModel() {
        mUserViewModel = ViewModelProvider(mActivity).get(UserViewModel::class.java)
    }

    override fun initLayout() {
        mLayoutID = R.layout.fragment_holder
    }

    override fun initView() {
        val data = mUserViewModel.user.value ?: return

        val titles: Array<String>
        val items: Array<Fragment>

        when {
/*            data.profile.total_manga > 0 -> {
                titles = arrayOf("收藏", "其他")
                items = arrayOf<Fragment>(
                        FragmentLikeIllust.newInstance(data.userId, Params.TYPE_PUBLIC),
                        FragmentUserRight()
                )
            }*/
            data.userId == Shaft.sUserModel.user.id -> {
                titles = arrayOf("信封", "感情箱", "日历")
                items = arrayOf<Fragment>(
                        FragmentUserLetter.newInstance(data.userId, false),
                        FragmentIMoodBox.newInstance(data.userId, false),
                        FragmentUserLetter.newInstance(data.userId, false),
//                        FragmentUserManga.newInstance(data.userId, false),
//                        FragmentUserRight()
                )
            }
            else -> {
                titles = arrayOf("信封", "日历")
                items = arrayOf<Fragment>(
                    FragmentUserLetter.newInstance(data.userId, false),
                    FragmentUserLetter.newInstance(data.userId, false),
//                        FragmentUserRight()
                )
            }
        }

        @Suppress("DEPRECATION")
        baseBind.viewPager.adapter = object : FragmentPagerAdapter(childFragmentManager) {

            override fun getItem(position: Int): Fragment {
                return items[position]
            }

            override fun getCount(): Int {
                return titles.size
            }

            override fun getPageTitle(position: Int): CharSequence {
                return titles[position]
            }
        }
        baseBind.tabLayout.setupWithViewPager(baseBind.viewPager)
        val listener = MyOnTabSelectedListener(items)
        baseBind.tabLayout.addOnTabSelectedListener(listener)
    }
}
