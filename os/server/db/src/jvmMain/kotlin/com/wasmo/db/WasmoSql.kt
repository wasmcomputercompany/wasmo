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
import wasmo.sql.s64
import wasmo.sql.sql
import wasmo.sql.string
import wit.wasmo.sql.v0_1_0.SqlValue

val AccountId.sql: SqlValue
  get() = id.sql
val AppSlug.sql: SqlValue
  get() = value.sql
val ComputerAccessId.sql: SqlValue
  get() = id.sql
val ComputerId.sql: SqlValue
  get() = id.sql
val ComputerSlug.sql: SqlValue
  get() = value.sql
val ComputerSpecId.sql: SqlValue
  get() = id.sql
val CookieId.sql: SqlValue
  get() = id.sql
val InstalledAppId.sql: SqlValue
  get() = id.sql
val InstalledAppReleaseId.sql: SqlValue
  get() = id.sql
val InstalledAppDatabaseId.sql: SqlValue
  get() = id.sql
val DatabaseSlug.sql: SqlValue
  get() = value.sql
val InviteId.sql: SqlValue
  get() = id.sql
val PasskeyId.sql: SqlValue
  get() = id.sql
val StripeCustomerId.sql: SqlValue
  get() = id.sql
val SubscriptionPeriodId.sql: SqlValue
  get() = id.sql
val UsernameSlug.sql: SqlValue
  get() = value.sql
val UserId.sql: SqlValue
  get() = id.sql
val WasmoFileAddress.sql: SqlValue
  get() = toString().sql

val SqlValue.accountId: AccountId
  get() = AccountId(s64)
val SqlValue.appSlug: AppSlug
  get() = AppSlug(string)
val SqlValue.computerAccessId: ComputerAccessId
  get() = ComputerAccessId(s64)
val SqlValue.subscriptionPeriodId: SubscriptionPeriodId
  get() = SubscriptionPeriodId(s64)
val SqlValue.computerId: ComputerId
  get() = ComputerId(s64)
val SqlValue.computerSlug: ComputerSlug
  get() = ComputerSlug(string)
val SqlValue.computerSpecId: ComputerSpecId
  get() = ComputerSpecId(s64)
val SqlValue.cookieId: CookieId
  get() = CookieId(s64)
val SqlValue.installedAppId: InstalledAppId
  get() = InstalledAppId(s64)
val SqlValue.installedAppReleaseId: InstalledAppReleaseId
  get() = InstalledAppReleaseId(s64)
val SqlValue.databaseSlug: DatabaseSlug
  get() = DatabaseSlug(string)
val SqlValue.installedAppDatabaseId: InstalledAppDatabaseId
  get() = InstalledAppDatabaseId(s64)
val SqlValue.inviteId: InviteId
  get() = InviteId(s64)
val SqlValue.linkedEmailAddressId: LinkedEmailAddressId
  get() = LinkedEmailAddressId(s64)
val SqlValue.passwordDigestId: PasswordDigestId
  get() = PasswordDigestId(s64)
val SqlValue.passkeyId: PasskeyId
  get() = PasskeyId(s64)
val SqlValue.permitId: PermitId
  get() = PermitId(s64)
val SqlValue.schemaVersionId: SchemaVersionId
  get() = SchemaVersionId(s64)
val SqlValue.stripeCustomerId: StripeCustomerId
  get() = StripeCustomerId(s64)
val SqlValue.userId: UserId
  get() = UserId(s64)
val SqlValue.usernameId: UsernameId
  get() = UsernameId(s64)
val SqlValue.wasmoFileAddress: WasmoFileAddress
  get() = string.toWasmoFileAddress()
