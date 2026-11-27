async def send_push_notification(recruiter_id: str, candidate_name: str):
    print(f"🔔 [PUSH] Отправлен пуш рекрутеру {recruiter_id}: Отчет по {candidate_name} готов!")
    return True