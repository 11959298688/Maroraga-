from datetime import datetime, timedelta

def simulate(shift, punch, direction, reason, justification, approved=False, biometric=False, existing=(), success=True):
    start=datetime.fromisoformat(shift); actual=datetime.fromisoformat(punch)
    if not start <= actual <= start+timedelta(hours=16): return 'review_date'
    if direction not in ('Entrada','Saída') or not reason.strip() or not justification.strip(): return 'review_fields'
    if (punch,direction) in existing: return 'duplicate'
    if not approved: return 'await_confirmation'
    if not biometric: return 'await_android_auth'
    if not success: return 'verify_before_retry'
    return {'actual_date':actual.date().isoformat(),'shift_date':start.date().isoformat(),'status':'simulated_verified'}
