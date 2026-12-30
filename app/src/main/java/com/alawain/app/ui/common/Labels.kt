package com.alawain.app.ui.common

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.alawain.app.R
import com.alawain.app.domain.Category
import com.alawain.app.domain.PaymentMethod
import com.alawain.app.domain.Period
import com.alawain.app.domain.SampleNote
import com.alawain.app.domain.TransactionType
import com.alawain.app.ui.theme.Palette

/** The name each choice shows on screen, in the user's language. */

@get:StringRes
val Category.label: Int
    get() = when (this) {
        Category.DINING -> R.string.category_dining
        Category.SHOPPING -> R.string.category_shopping
        Category.TRANSPORT -> R.string.category_transport
        Category.HOUSING -> R.string.category_housing
        Category.BILLS -> R.string.category_bills
        Category.HEALTH -> R.string.category_health
        Category.LEISURE -> R.string.category_leisure
        Category.EDUCATION -> R.string.category_education
        Category.OTHER -> R.string.category_other
        Category.SALARY -> R.string.category_salary
        Category.FREELANCE -> R.string.category_freelance
        Category.GIFT -> R.string.category_gift
        Category.OTHER_INCOME -> R.string.category_other_income
    }

@get:StringRes
val PaymentMethod.label: Int
    get() = when (this) {
        PaymentMethod.MADA -> R.string.payment_mada
        PaymentMethod.CREDIT_CARD -> R.string.payment_credit_card
        PaymentMethod.CASH -> R.string.payment_cash
        PaymentMethod.TRANSFER -> R.string.payment_transfer
    }

@get:StringRes
val TransactionType.label: Int
    get() = when (this) {
        TransactionType.EXPENSE -> R.string.type_expense
        TransactionType.INCOME -> R.string.type_income
    }

@get:StringRes
val Period.label: Int
    get() = when (this) {
        Period.ALL -> R.string.filter_period_all
        Period.THIS_CYCLE -> R.string.filter_period_this_cycle
        Period.LAST_CYCLE -> R.string.filter_period_last_cycle
    }

@get:StringRes
val SampleNote.label: Int
    get() = when (this) {
        SampleNote.LUNCH -> R.string.sample_lunch
        SampleNote.DINNER -> R.string.sample_dinner
        SampleNote.COFFEE -> R.string.sample_coffee
        SampleNote.GROCERIES -> R.string.sample_groceries
        SampleNote.FUEL -> R.string.sample_fuel
        SampleNote.TAXI -> R.string.sample_taxi
        SampleNote.RENT -> R.string.sample_rent
        SampleNote.ELECTRICITY -> R.string.sample_electricity
        SampleNote.INTERNET -> R.string.sample_internet
        SampleNote.CLOTHES -> R.string.sample_clothes
        SampleNote.GIFT -> R.string.sample_gift
        SampleNote.CINEMA -> R.string.sample_cinema
        SampleNote.PHARMACY -> R.string.sample_pharmacy
        SampleNote.COURSE -> R.string.sample_course
        SampleNote.BOOK -> R.string.sample_book
        SampleNote.DESIGN_WORK -> R.string.sample_design_work
    }

/** Text that stays readable on [colorOf]. */
fun Palette.textOn(category: Category): Color = when (category) {
    Category.HOUSING -> onHousing
    Category.BILLS, Category.HEALTH, Category.LEISURE, Category.EDUCATION, Category.GIFT -> onDeepCategory
    else -> onCategory
}

fun Palette.colorOf(category: Category): Color = when (category) {
    Category.DINING -> dining
    Category.SHOPPING -> shopping
    Category.TRANSPORT -> transport
    Category.HOUSING -> housing
    Category.BILLS -> bills
    Category.HEALTH -> health
    Category.LEISURE -> leisure
    Category.EDUCATION -> education
    Category.OTHER, Category.OTHER_INCOME -> other
    Category.SALARY -> shopping
    Category.FREELANCE -> dining
    Category.GIFT -> leisure
}
