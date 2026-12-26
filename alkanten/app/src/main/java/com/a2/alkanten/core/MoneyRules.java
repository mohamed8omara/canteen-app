package com.a2.alkanten.core;

/**
 * قواعد الشغل كما جاوب محمد عليها (٢٦ ديسمبر ٢٠٢٦).
 * التطبيق بيقرأ من هنا، فأي قاعدة تتغير بتتغير في مكان واحد.
 */
public final class MoneyRules {

    private MoneyRules() {}

    /** البيع النقدي والآجل الاتنين مسموحين. */
    public static final boolean ALLOW_CASH_SALES = true;

    /** أي دفعة بتتخصم أوتوماتيك من اللي عليه، والزيادة تبقى رصيد له. */
    public static final boolean PAYMENT_OFFSETS_BALANCE = true;

    /** فاتورة الشراء الجديدة بتحدّث سعر الصنف، والحركات القديمة بتحتفظ بسعرها. */
    public static final boolean NEW_PURCHASE_UPDATES_ITEM_PRICE = true;

    /** مبلغ البون يدوي من غير سقف. */
    public static final long VOUCHER_MAX = 0L;

    /** الصورة مطلوبة مع فاتورة الشراء ومع البون (تنبيه وتأكيد قبل الحفظ من غيرها). */
    public static final boolean PHOTO_REQUIRED = true;

    /** فاتورة الشراء لازم مورد وبند واحد على الأقل. */
    public static final boolean PURCHASE_REQUIRES_INVOICE = true;

    /** اسم الصنف ما يتكررش — لو موجود بنعدّل القديم بدل ما نضيف جديد. */
    public static final boolean PREVENT_DUPLICATE_ITEMS = true;
}
