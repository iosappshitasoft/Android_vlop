package com.app.alhawanajd

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment.STYLE_NORMAL
import androidx.fragment.app.FragmentManager
import com.app.alhawanajd.databinding.BtmSheetLiveAllowBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

fun interface OnAlertNegativeClickListener {
    fun onNegative(from: String)
}

fun interface OnAlertPositiveClickListener {
    fun onPositive(from: String)
}

class AlertBtmsheet : BottomSheetDialogFragment() {

    lateinit var bind: BtmSheetLiveAllowBinding
    private var from: String = ""
    private var msg: String = ""
    private var onNegativeBtnClicked: OnAlertNegativeClickListener? = null
    private var onPositiveBtnClicked: OnAlertPositiveClickListener? = null

    companion object {
        private const val TAG = "AlertBtmsheet"
        lateinit var dialog: AlertBtmsheet

        @JvmStatic
        @JvmOverloads
        fun getInstance(
            context: Context,
            fragmentManager: FragmentManager,
            from: String,
            msg: String = "",
            onNegativeBtnClicked: OnAlertNegativeClickListener,
            onPositiveBtnClicked: OnAlertPositiveClickListener
        ): AlertBtmsheet {
            dialog = AlertBtmsheet().apply {
                this.from = from
                this.msg = msg
                this.onNegativeBtnClicked = onNegativeBtnClicked
                this.onPositiveBtnClicked = onPositiveBtnClicked
            }
            dialog.show(fragmentManager, TAG)
            return dialog
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind = BtmSheetLiveAllowBinding.inflate(layoutInflater)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (from.startsWith("validAmount_")) {
            bind.alertTxt.text = getString(R.string.action_needed)
            bind.secondaryTxt.text = from.replace("validAmount_", "")
            bind.secondaryTxt.visibility = View.VISIBLE
            bind.applyGuest.visibility = View.VISIBLE
            bind.positiveBtnLay.visibility = View.GONE
            bind.applyGuest.text = getString(R.string.okay)
        } else {
            when (from) {
                "verifyProfile" -> {
                    bind.alertTxt.text = getString(R.string.action_needed)
                    bind.secondaryTxt.text = getString(R.string.please_validate_profile)
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.applyGuest.visibility = View.GONE
                    bind.positiveBtnLay.visibility = View.VISIBLE
                    bind.positiveBtn.text = getString(R.string.okay)
                    bind.cancelBtn.text = getString(R.string.cancel)
                }
                "request sent" -> {
                    bind.alertTxt.text = getString(R.string.request_success_new)
                    bind.secondaryTxt.text = getString(R.string.credited_amount_note)
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.applyGuest.visibility = View.VISIBLE
                    bind.positiveBtnLay.visibility = View.GONE
                    bind.applyGuest.text = getString(R.string.okay)
                }
                "response" -> {
                    bind.alertTxt.text = getString(R.string.payout_failed)
                    bind.secondaryTxt.text = msg
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.applyGuest.visibility = View.VISIBLE
                    bind.positiveBtnLay.visibility = View.GONE
                    bind.applyGuest.text = getString(R.string.okay)
                }
            }
        }

        bind.applyGuest.setOnClickListener {
            App.preventMultipleClick(it)
            onPositiveBtnClicked?.onPositive(from)
            dismiss()
        }

        bind.positiveBtn.setOnClickListener {
            App.preventMultipleClick(it)
            onPositiveBtnClicked?.onPositive(from)
            dismiss()
        }
        bind.cancelBtn.setOnClickListener {
            App.preventMultipleClick(it)
            onNegativeBtnClicked?.onNegative(from)
            dismiss()
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
    }
}
