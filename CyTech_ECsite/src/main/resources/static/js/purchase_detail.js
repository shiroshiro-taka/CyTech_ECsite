document.addEventListener('DOMContentLoaded', function() {
    // お届け先情報
    const registeredAddressRadio = document.getElementById('registeredAddress');
    const newAddressRadio = document.getElementById('newAddress');
    const registeredAddressSelect = document.getElementById('registeredAddressSelect');
    const newAddressInputs = document.querySelectorAll('.new-address-form input');
    
    // 支払い情報
    const registeredCardRadio = document.getElementById('registeredCard');
    const newCardRadio = document.getElementById('newCard');
    const registeredCardSelect = document.getElementById('registeredCardSelect');
    const newCardInputs = document.querySelectorAll('.new-card-form input');

    function updateAddressState() {
        const isNewAddress = newAddressRadio.checked;
        
        if (registeredAddressSelect) {
            registeredAddressSelect.disabled = isNewAddress;
        }
        newAddressInputs.forEach(input => input.disabled = !isNewAddress);
    }

    function updatePaymentState() {
        const isNewCard = newCardRadio.checked;
        
        if (registeredCardSelect) {
            registeredCardSelect.disabled = isNewCard;
        }
        newCardInputs.forEach(input => input.disabled = !isNewCard);
    }

    // イベントリスナー
    if (registeredAddressRadio) registeredAddressRadio.addEventListener('change', updateAddressState);
    if (newAddressRadio) newAddressRadio.addEventListener('change', updateAddressState);
    
    if (registeredCardRadio) registeredCardRadio.addEventListener('change', updatePaymentState);
    if (newCardRadio) newCardRadio.addEventListener('change', updatePaymentState);

    // ページ読み込み時の初期状態を設定
    updateAddressState();
    updatePaymentState();
});
