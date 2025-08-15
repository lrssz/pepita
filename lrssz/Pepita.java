package lrssz;

import robocode.*;
import static robocode.util.Utils.normalRelativeAngleDegrees;
import java.awt.Color;

 /* Pepita - a robot by Lorena
 */
public class Pepita extends AdvancedRobot {
	private String alvo = null;
	
	public void run() {
		setAdjustGunForRobotTurn(true); 
        setAdjustRadarForGunTurn(true);
		setAdjustRadarForRobotTurn(true);
		
		setBodyColor(new Color(128, 0, 128));
		setGunColor(Color.white);
		setRadarColor(Color.white);
		setScanColor(Color.white);
		setBulletColor(Color.black);

		setTurnRadarRight(Double.POSITIVE_INFINITY);
		
		while(true) {
			moveSafely();
			if (getRadarTurnRemaining() == 0) {
                setTurnRadarRight(Double.POSITIVE_INFINITY);
            }
            execute();
		}
	}
	
	public void onRobotDeath(RobotDeathEvent e) {
    	if (alvo != null && e.getName().equals(alvo)) {
        	out.println("Alvo " + alvo + " foi destruído. Procurando novo alvo...");
        	alvo = null;
    	}
	}

	public void onScannedRobot(ScannedRobotEvent e) {
		if (alvo == null || e.getName().equals(alvo)) {
            alvo = e.getName();
        } else {
			return;
		}
		
		double anguloAbsoluto = getHeading() + e.getBearing();
		double anguloRadar = normalRelativeAngleDegrees(anguloAbsoluto - getRadarHeading());
        double anguloCanhao = normalRelativeAngleDegrees(anguloAbsoluto - getGunHeading());
        
		setTurnRadarRight(anguloRadar + Math.signum(anguloRadar) * 20);
        
		double bulletPower = Math.min(3.0, 400 / e.getDistance());
		double bulletSpeed = 20 - 3 * bulletPower;
		double time = e.getDistance() / bulletSpeed;
        
		double anguloMovimento = normalRelativeAngleDegrees(e.getBearing() + 90);
		setTurnRight(anguloMovimento);
		setAhead(100);
		
		double enemyHeading = Math.toRadians(e.getHeading());
        double enemyVelocity = e.getVelocity();
        double myX = getX();
        double myY = getY();

        double enemyX = myX + Math.sin(Math.toRadians(getHeading() + e.getBearing())) * e.getDistance();
        double enemyY = myY + Math.cos(Math.toRadians(getHeading() + e.getBearing())) * e.getDistance();

        double predictedX = enemyX + Math.sin(enemyHeading) * enemyVelocity * time;
        double predictedY = enemyY + Math.cos(enemyHeading) * enemyVelocity * time;
	
		predictedX = Math.max(Math.min(predictedX, getBattleFieldWidth() - 18), 18);
        predictedY = Math.max(Math.min(predictedY, getBattleFieldHeight() - 18), 18);

        double anguloTiro = Math.toDegrees(Math.atan2(predictedX - myX, predictedY - myY));
        anguloCanhao = normalRelativeAngleDegrees(anguloTiro - getGunHeading());
        setTurnGunRight(anguloCanhao);

        if (Math.abs(anguloCanhao) < 10 && getGunHeat() == 0) {
            fire(bulletPower);
        }

		anguloMovimento = normalRelativeAngleDegrees(e.getBearing() + 90 - (15 * Math.random()));
        setTurnRight(anguloMovimento);
        if (Math.random() > 0.5) {
            setAhead(150);
        } else {
            setBack(150);
        }
	}
	
	public void onHitRobot(HitRobotEvent e) {
		alvo = e.getName();
		back(50);
	}

	public void onHitByBullet(HitByBulletEvent e) {
		double anguloDoTiro = e.getHeading(); 
    	double virarCanhao = normalRelativeAngleDegrees(anguloDoTiro - getGunHeading());

    	setTurnGunRight(virarCanhao);
    	waitFor(new GunTurnCompleteCondition(this));
   
    	if (getGunHeat() == 0) {
        	fire(2.0); 
    	}

    	setTurnRight(normalRelativeAngleDegrees(90 - (getHeading() - anguloDoTiro)));
    	setAhead(100);
	}
	
	public void onHitWall(HitWallEvent e) {
		back(50);
		turnRight(90);
	}	
	
	private void moveSafely() {
	    double margem = 60; 
	    double x = getX();
	    double y = getY();
		double largura = getBattleFieldWidth();
    	double altura = getBattleFieldHeight();
	
	    if (x < margem) {
	        setTurnRight(normalRelativeAngleDegrees(90 - getHeading()));
	        setAhead(100);
	    } else if (x > largura - margem) {
	        setTurnRight(normalRelativeAngleDegrees(270 - getHeading()));
	        setAhead(100);
	    }
	
	    if (y < margem) {
	        setTurnRight(normalRelativeAngleDegrees(0 - getHeading()));
	        setAhead(100);
	    } else if (y > largura - margem) {
	        setTurnRight(normalRelativeAngleDegrees(180 - getHeading()));
	        setAhead(100);
	    }
}

}