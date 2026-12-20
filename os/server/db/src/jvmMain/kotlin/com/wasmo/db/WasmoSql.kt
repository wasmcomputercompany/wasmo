package com.wasmo.db

import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.ComputerAccessId
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.ComputerSpecId
import com.wasmo.identifiers.CookieId
import com.wasmo.identifiers.DatabaseSlug
import com.wasmo.identifiers.InstalledAppDatabaseId
import com.wasmo.identifiers.InstalledAppId
import com.wasmo.identifiers.InstalledAppReleaseId
import com.wasmo.identifiers.InviteId
import com.wasmo.identifiers.LinkedEmailAddressId
import com.wasmo.identifiers.PasskeyId
import com.wasmo.identifiers.PasswordDigestId
import com.wasmo.identifiers.PermitId
import com.wasmo.identifiers.SchemaVersionId
import com.wasmo.identifiers.StripeCustomerId
import com.wasmo.identifiers.SubscriptionPeriodId
import com.wasmo.identifiers.UserId
import com.wasmo.identifiers.UsernameId
import com.wasmo.identifiers.UsernameSlug
import com.wasmo.identifiers.WasmoFileAddress
import com.wasmo.identifiers.WasmoFileAddress.Companion.toWasmoFileAddress
import wasmo.sql.getS64
import wasmo.sql.getString
import wasmo.sql.sqlS64
import wasmo.sql.sqlString
import wit.wasmo.sql.v0_1_0.SqlRow

fun sqlAccountId(index: Int, value: AccountId?) = sqlS64(index, value?.id)
fun sqlAppSlug(index: Int, value: AppSlug?) = sqlString(index, value?.value)
fun sqlComputerAccessId(index: Int, value: ComputerAccessId?) = sqlS64(index, value?.id)
fun sqlComputerId(index: Int, value: ComputerId?) = sqlS64(index, value?.id)
fun sqlComputerSlug(index: Int, value: ComputerSlug?) = sqlString(index, value?.value)
fun sqlComputerSpecId(index: Int, value: ComputerSpecId?) = sqlS64(index, value?.id)
fun sqlCookieId(index: Int, value: CookieId?) = sqlS64(index, value?.id)
fun sqlInstalledAppId(index: Int, value: InstalledAppId?) = sqlS64(index, value?.id)
fun sqlInstalledAppReleaseId(index: Int, value: InstalledAppReleaseId?) = sqlS64(index, value?.id)
fun sqlInstalledAppDatabaseId(index: Int, value: InstalledAppDatabaseId?) = sqlS64(index, value?.id)
fun sqlDatabaseSlug(index: Int, value: DatabaseSlug?) = sqlString(index, value?.value)
fun sqlInviteId(index: Int, value: InviteId?) = sqlS64(index, value?.id)
fun sqlPasskeyId(index: Int, value: PasskeyId?) = sqlS64(index, value?.id)
fun sqlStripeCustomerId(index: Int, value: StripeCustomerId?) = sqlS64(index, value?.id)
fun sqlSubscriptionPeriodId(index: Int, value: SubscriptionPeriodId?) = sqlS64(index, value?.id)
fun sqlUsername(index: Int, value: UsernameSlug?) = sqlString(index, value?.value)
fun sqlUserId(index: Int, value: UserId?) = sqlS64(index, value?.id)
fun sqlWasmoFileAddress(index: Int, value: WasmoFileAddress?) = sqlString(index, value?.toString())

fun SqlRow.getAccountId(index: Int) = AccountId(getS64(index)!!)
fun SqlRow.getAccountIdOrNull(index: Int) = getS64(index)?.let { AccountId(it) }
fun SqlRow.getAppSlug(index: Int) = AppSlug(getString(index)!!)
fun SqlRow.getComputerAccessId(index: Int) = ComputerAccessId(getS64(index)!!)
fun SqlRow.getComputerAccessIdOrNull(index: Int) = getS64(index)?.let { ComputerAccessId(it) }
fun SqlRow.getSubscriptionPeriodId(index: Int) = SubscriptionPeriodId(getS64(index)!!)
fun SqlRow.getSubscriptionPeriodIdOrNull(index: Int) = getS64(index)?.let { SubscriptionPeriodId(it) }
fun SqlRow.getComputerId(index: Int) = ComputerId(getS64(index)!!)
fun SqlRow.getComputerIdOrNull(index: Int) = getS64(index)?.let { ComputerId(it) }
fun SqlRow.getComputerSlug(index: Int) = ComputerSlug(getString(index)!!)
fun SqlRow.getComputerSpecId(index: Int) = ComputerSpecId(getS64(index)!!)
fun SqlRow.getComputerSpecIdOrNull(index: Int) = getS64(index)?.let { ComputerSpecId(it) }
fun SqlRow.getCookieId(index: Int) = CookieId(getS64(index)!!)
fun SqlRow.getCookieIdOrNull(index: Int) = getS64(index)?.let { CookieId(it) }
fun SqlRow.getInstalledAppId(index: Int) = InstalledAppId(getS64(index)!!)
fun SqlRow.getInstalledAppIdOrNull(index: Int) = getS64(index)?.let { InstalledAppId(it) }
fun SqlRow.getInstalledAppReleaseId(index: Int) = InstalledAppReleaseId(getS64(index)!!)
fun SqlRow.getInstalledAppReleaseIdOrNull(index: Int) = getS64(index)?.let { InstalledAppReleaseId(it) }
fun SqlRow.getDatabaseSlug(index: Int) = DatabaseSlug(getString(index)!!)
fun SqlRow.getInstalledAppDatabaseId(index: Int) = InstalledAppDatabaseId(getS64(index)!!)
fun SqlRow.getInstalledAppDatabaseIdOrNull(index: Int) = getS64(index)?.let { InstalledAppDatabaseId(it) }
fun SqlRow.getInviteId(index: Int) = InviteId(getS64(index)!!)
fun SqlRow.getLinkedEmailAddressId(index: Int) = LinkedEmailAddressId(getS64(index)!!)
fun SqlRow.getPasswordDigestId(index: Int) = PasswordDigestId(getS64(index)!!)
fun SqlRow.getPasskeyId(index: Int) = PasskeyId(getS64(index)!!)
fun SqlRow.getPermitId(index: Int) = PermitId(getS64(index)!!)
fun SqlRow.getSchemaVersionId(index: Int) = SchemaVersionId(getS64(index)!!)
fun SqlRow.getStripeCustomerId(index: Int) = StripeCustomerId(getS64(index)!!)
fun SqlRow.getUserId(index: Int) = UserId(getS64(index)!!)
fun SqlRow.getUsernameId(index: Int) = UsernameId(getS64(index)!!)
fun SqlRow.getWasmoFileAddress(index: Int) = getString(index)!!.toWasmoFileAddress()
