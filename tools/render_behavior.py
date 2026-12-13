#!/usr/bin/env python3
from pathlib import Path
import html
d=Path(__file__).resolve().parents[1]/'diagrams'
ink='#202b35'; border='#56616d'; fill='#f4f6f8'; accent='#49545d'
def start(w,h):
 return [f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}"><defs><marker id="arrow" markerWidth="8" markerHeight="7" refX="7" refY="3.5" orient="auto"><path d="M0 0 L8 3.5 L0 7z" fill="{ink}"/></marker></defs><rect width="100%" height="100%" fill="white"/><g font-family="DejaVu Sans,sans-serif" fill="{ink}" font-size="15">']
def txt(x,y,s,size=15,anchor="middle",weight="normal"):
 return f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-size="{size}" font-weight="{weight}">{html.escape(s)}</text>'
def rect(x,y,w,h,color=fill,stroke=border,rx=5):
 return f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="{color}" stroke="{stroke}" rx="{rx}"/>'
def line(x1,y1,x2,y2,arrow=False,dash=False):
 return f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="{border}" stroke-width="1.5"'+(' stroke-dasharray="6 5"' if dash else '')+(' marker-end="url(#arrow)"' if arrow else '')+'/>'
def path(points,arrow=True):
 return f'<polyline points="{" ".join(f"{x},{y}" for x,y in points)}" fill="none" stroke="{border}" stroke-width="1.5"'+(' marker-end="url(#arrow)"' if arrow else '')+'/>'
def write(name,s): (d/name).write_text("".join(s)+'</g></svg>\n')
def actor(x,y,label):
 return [f'<circle cx="{x}" cy="{y-30}" r="13" fill="white" stroke="{ink}" stroke-width="2"/>',line(x,y-17,x,y+20),line(x-28,y-7,x+28,y-7),line(x,y+20,x-23,y+49),line(x,y+20,x+23,y+49),txt(x,y+73,label,14,weight="bold")]
# Use cases: compact role groups, one system boundary, actors outside.
s=start(1280,800)
s += [txt(640,32,'Диаграмма прецедентов',24,weight='bold'),rect(205,55,870,720,'#ffffff','#49545d',2),txt(640,86,'Университетская информационная система',18,weight='bold')]
groups=[
 ('Администратор',105,304,425,[('UC1','Зарегистрировать сотрудника'),('UC2','Создать факультет'),('UC3','Добавить кафедру'),('UC4','Прикрепить сотрудника к кафедре'),('UC5','Зарегистрировать студента'),('UC6','Просмотреть справочник')],[130,195,260,325,390,455]),
 ('Научный сотрудник',1170,220,855,[('UC7','Создать проект'),('UC8','Назначить участие в проекте'),('UC9','Просмотреть проекты')],[130,215,300]),
 ('Преподаватель',1170,580,855,[('UC10','Создать курс'),('UC11','Назначить преподавателя на курс'),('UC12','Просмотреть уведомления')],[470,555,640]),
 ('Студент',105,640,425,[('UC13','Просмотреть доступные курсы'),('UC14','Записаться на курс')],[595,685])]
for role,ax,ay,cx,cases,ys in groups:
 side=1 if ax<cx else -1
 for cy in ys:s += [line(ax+side*28,ay-7,cx-side*185,cy)]
 s+=actor(ax,ay,role)
 for (num,case),cy in zip(cases,ys):
  s += [f'<ellipse cx="{cx}" cy="{cy}" rx="185" ry="28" fill="#ffffff" stroke="#49545d" stroke-width="1.4"/>',txt(cx,cy-5,num,10,weight='bold'),txt(cx,cy+13,case,14)]
write('use-case.svg',s)
# Sequence: actual methods plus guarded rejection.
s=start(1520,1000); s += [txt(760,32,'UC14 · Запись студента на курс',24,weight='bold')]
xs=[100,345,600,860,1115,1390]; names=['Студент (актор)','app : Main','university : University','course : Course','student : Student','lecturer : Lecturer']
for x,label in zip(xs,names):
 s += [rect(x-98,57,196,42,fill,border,4),txt(x,83,label,14,weight='bold'),line(x,99,x,963,dash=True)]
# Activation intervals reflect call stack; optional branches are represented by alt frames.
for x,y,end in [(xs[1],132,920),(xs[2],220,884),(xs[3],382,752),(xs[4],451,472),(xs[5],521,559)]:
 s += [rect(x-6,y,12,end-y,'#ffffff','#49545d',0)]
def msg(a,b,y,label,ret=False):
 return [line(xs[a],y,xs[b],y,True,ret),txt((xs[a]+xs[b])/2,y-8,label,12)]
def selfmsg(a,y,label):
 x=xs[a]; return [path([(x,y),(x+50,y),(x+50,y+20),(x,y+20)]),txt(x+56,y+10,label,12,'start')]
s += msg(0,1,132,'ввод enroll')
s += selfmsg(1,159,'enrollCourse(id, courseId)')
s += msg(1,2,220,'enrollStudent(id, courseId)')
s += selfmsg(2,246,'findStudent(id)')+selfmsg(2,288,'findCourse(courseId)')
s += [rect(16,330,1485,609,'none',border,0),rect(16,330,50,24,'#dfebe8',border,0),txt(41,346,'alt',12,weight='bold'),txt(76,346,'[студент и курс найдены]',12,'start')]
s += msg(2,3,382,'enroll(student)')
s += [rect(29,402,1460,410,'none',border,0),rect(29,402,50,24,'#dfebe8',border,0),txt(54,418,'alt',12,weight='bold'),txt(92,418,'[место есть, записи нет]',12,'start')]
s += msg(3,4,451,'attachCourse(this)')
s += [rect(760,473,740,106,'none',border,0),rect(760,473,56,24,'#dfebe8',border,0),txt(788,489,'loop',12,weight='bold'),txt(830,489,'[каждый преподаватель]',12,'start')]
s += msg(3,5,521,'notifyEnrollment(student, this)')+msg(5,3,559,'уведомление сохранено',True)
s += msg(3,2,609,'запись выполнена',True)+msg(2,1,646,'успешно',True)+msg(1,0,683,'запись подтверждена',True)
s += [line(29,705,1489,705,dash=True),txt(41,721,'[повторная запись или нет мест]',12,'start')]
s += msg(3,2,752,'IllegalArgumentException',True)+msg(2,1,780,'исключение',True)+msg(1,0,804,'сообщение об ошибке',True)
s += [line(16,830,1501,830,dash=True),txt(27,848,'[студент или курс не найден]',12,'start')]
s += msg(2,1,884,'IllegalArgumentException',True)+msg(1,0,920,'сообщение об ошибке',True)
write('sequence.svg',s)
# Swimlane activity. Each action is assigned to its responsible participant.
s=start(1320,900); s += [txt(660,35,'UC14 · Диаграмма активностей: запись на курс',23,weight='bold')]
lanes=[(20,320,'Студент'),(340,320,'Система'),(660,320,'Курс'),(980,320,'Преподаватель')]
for x,w,l in lanes:
 s += [rect(x,54,w,826,'#ffffff','#aab4bd',0),rect(x,54,w,45,'#edf0f3','#aab4bd',0),txt(x+w/2,82,l,16,weight='bold')]
def action(x,y,lines,color=fill,w=244):
 out=[rect(x-w/2,y-26,w,52,color,border,9)]
 for i,l in enumerate(lines):out.append(txt(x,y+(i-(len(lines)-1)/2)*15+5,l,13))
 return out
def decision(x,y,lines):
 out=[f'<polygon points="{x},{y-38} {x+130},{y} {x},{y+38} {x-130},{y}" fill="#fef3cf" stroke="{border}"/>']
 for i,l in enumerate(lines):out.append(txt(x,y+(i-(len(lines)-1)/2)*15+5,l,13))
 return out
# Routes drawn first, labels and actions on top.
s += [f'<circle cx="180" cy="127" r="10" fill="{ink}"/>',line(180,137,180,158,True)]
s += path([(180,210),(180,228),(500,228),(500,250)])
s += line(500,302,500,322,True)
s += path([(630,360),(820,360),(820,399)])
s += line(820,451,820,473,True)
s += line(820,549,820,579,True)
s += line(820,631,820,653,True)
s += path([(820,705),(820,726),(1140,726),(1140,750)])
s += path([(1018,776),(958,776),(958,812),(622,812)])
s += path([(378,812),(302,812)])
s += path([(180,838),(180,853)])
# Rejection arrows route on separate vertical track.
s += path([(500,398),(500,430),(460,430),(460,481)])
s += path([(690,511),(622,511)])
s += path([(378,507),(180,507),(180,554)])
s += path([(58,580),(39,580),(39,864),(169,864)],True)
s += [txt(695,348,'да',12),txt(513,418,'нет',12),txt(833,571,'да',12),txt(650,501,'нет',12)]
s += action(180,184,['Ввести номер студента','и ID курса'])
s += action(500,276,['Найти студента','и курс'])
s += decision(500,360,['Оба найдены?'])
s += action(820,425,['Проверить наличие записи','и свободного места'])
s += decision(820,511,['Запись возможна?'])
s += action(820,605,['Добавить студента','в коллекцию курса'])
s += action(820,679,['Обновить список курсов','объекта Student'])
s += action(1140,776,['Сохранить уведомление','о записи'])
s += action(500,812,['Вывести подтверждение'],'#dff4e7')
s += action(180,812,['Получить подтверждение'],'#dff4e7')
s += action(500,507,['Вывести причину отказа'],'#fce5e4')
s += action(180,580,['Получить сообщение','об ошибке'],'#fce5e4')
s += [f'<circle cx="180" cy="864" r="11" fill="white" stroke="{ink}" stroke-width="1.5"/><circle cx="180" cy="864" r="7" fill="{ink}"/>']
write('activity.svg',s)
