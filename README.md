# Recruits No Float (NeoForge 1.21.1) - v7

ต่อยอดจาก v6 โดยตัดการขยาย `maxDistanceToWaypoint` ออก และแก้ปัญหา orbital looping / ระยะไกลแบบเบาเครื่อง:
- ปิด `RecruitFloatGoal` เฉพาะ Recruit ที่สวม `create:copper_diving_boots` หรือ `create:netherite_diving_boots`
- ปรับ `PathType.WATER` และ `PathType.WATER_BORDER` malus เป็น `0.0F` ใน `tick`
- ดัก `RecruitsPathNodeEvaluator.getPathTypeOfMob` (แบบ `require = 0`) เพื่อคืนค่า `WALKABLE` สำหรับน้ำ
- ปิดการถูกน้ำ/ของเหลวดัน (`isPushedByFluid` คืนค่า `false`) เฉพาะ Recruit ที่สวมรองเท้าดำน้ำ
- **[ใหม่ใน v7]** เบรกแรงเฉื่อยแนวราบ (`0.85D`) และหยุดเมื่อเข้าใกล้ `targetPos` (`<= 1.2` บล็อก) ตอนอยู่ในน้ำ เพื่อตัดอาการวิ่งวนเฉียดเป้าหมาย
- **[ใหม่ใน v7]** ถ้าสั่งเดินไกลในน้ำ (> 28 บล็อก) และยังหาเส้นทางไม่สำเร็จ/ติดอยู่กับที่ จะขยับเป้าหมายย่อย (chunked waypoint) ทีละ ~24 บล็อกแบบมี cooldown (ทุก 40 tick)
