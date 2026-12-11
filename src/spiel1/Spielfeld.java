package spiel1;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.*;

import java.awt.*;
import java.awt.RadialGradientPaint;

public class Spielfeld extends JPanel implements MouseListener, MouseMotionListener, TimeController, CameraController, MunitionGiver, MouseController{ // JPanel ist eine Klasse, in der gezeichnet werden kann


	// Transparent 16 x 16 pixel cursor image.
	BufferedImage cursorImg = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);

	private String cursor= "Player";
	private double sniperCursorSichtbarkeit = 0;

	//blank cursor.
	Cursor blankCursor = Toolkit.getDefaultToolkit().createCustomCursor(//https://stackoverflow.com/questions/1984071/how-to-hide-cursor-in-a-swing-application
			cursorImg, new Point(0, 0), "blank cursor");


	//jpanel
	private final Dimension prefSize = new Dimension(1920,1080);
	
	private int shaketimer=2;

	Timer slowingTimer = new Timer(13, ()-> {
		if (timeMultiplyer <= .25) {
			timeMultiplyer=.25;
			return false;
		}else{
			timeMultiplyer-=.1;
			return true;
		}

	});

	Timer speedUpTimer = new Timer(13,()-> {
		if (timeMultiplyer >= 1) {
			timeMultiplyer=1;// da es wegen floating point error größer ist
			return false;
		}else{
			timeMultiplyer+=.1;
			return true;
		}
	});

	private PointingJoint pointingJoint = new PointingJoint(new Joint[]{},20,new Vector2(0,0));
	private final Player player = new Player(new Transform(new Vector2(1000,250),0, new Vector2(0,0)), 10, 10,new Joint[]{new Joint(new Joint[] {new Joint(new Joint[] {	new Joint(new Joint[] {},18,new Vector2(-13,0)),	new Joint(new Joint[] {},18,new Vector2(13,0))	},18),	pointingJoint,	new Joint(new Joint[] {},18,new Vector2(13,0))	},6)});
	private boolean drawPlayer;

	private RoundJoint kopfJoint = new RoundJoint(10);
	private Joint halsJoint = new Joint(new Joint[] {kopfJoint},new Vector2(0,1),6);
	private Joint spielerMausZeiger = new Joint(new Joint[]{	new Joint(new Joint[]{	halsJoint	,	new Joint(new Joint[] {},18,new Vector2(-13,0))	,	new Joint(new Joint[]{	new Joint(new Joint[] {},18,new Vector2(-13,0))	,	new Joint(new Joint[] {},18,new Vector2(13,0))	},18)	,},18)	},0)	;

	private EnemyArea[]	currentArea = new EnemyArea[2];
	static final int AreaWidth = 3000;
	static final int AreaHeight = 4000;

	private  ArrayList<EnemyArea> Areas = new ArrayList<>();

	private Sword sword;
	private Spear spear;
	private Grapplinghook grapple;
	//private Staubsauger staubsauger; nicht mehr verwendet, weil zu schwer zu steuern
	private SchwungSeil schwungSeil;
	private Shotgun shotgun;
	private Sniper sniper;

	private Weapon[] weapons;
	
	private Weapon leftWeapon = null;
	private Weapon rightWeapon = null;

	private static double timeMultiplyer = 1;
	
	//camera für scrollen (links unten die ecke ist die kamerapos
	static Vector2 cameraPos= new Vector2(0,0);
	private Vector2 mausPos=new Vector2(0,0);
	private Vector2 JPanelMausPos = new Vector2(0,0);
	
	public static double screenHeight;//wird in SpielFenster gesetzt
	public static double screenWidth;

	static int money = 0;//vllt nicht static weil es so schon mitgegeben wird

	private String erklaerstring = "";
	
	//Buttons
    Button startButton;
    private BufferedImage startButtonNeutral;
    private BufferedImage startButtonPressed;

    Button leftUpgradeButton;
    Button rightUpgradeButton;

	private BufferedImage shopButton;
    
    Button swordButton;
    private BufferedImage swordButtonNeutral;
    
	Button spearButton;
    private BufferedImage spearButtonNeutral;

    Button grapplingButton;
    private BufferedImage grapplingButtonNeutral;
    
	Button staubsaugerButton;
    private BufferedImage staubsaugerButtonNeutral;
    private BufferedImage staubsaugerButtonPressed;
    
    Button schwungSeilButton;
    private BufferedImage schwungSeilButtonNeutral;
    private BufferedImage schwungSeilButtonPressed;

	Button shotgunButton;

	Button sniperButton;

	private Button[] selectionButtons= {swordButton,spearButton,grapplingButton,staubsaugerButton,schwungSeilButton,shotgunButton,sniperButton};
    private Button[] buttons;

	private String currentScreen= "spiel"; // aktueller Bildschirmstatus
    /*
    * start: Spiel ist gestoppt, wartet auf Doppelklick
    * spiel: Spiel läuft
    * */


   

    private javax.swing.Timer t; // Timer, der in regelmäßigen Abständen die Methode doOnTick() aufruft

	boolean isEnded= false;

    private int score=0;
    private int highscore=0;

	// definition vom rechteck das runterfällt.
	private Vector2 endscreenPanelfinaltopLeft;
	private Vector2 endscreenPaneltopLeft;
	private Vector2 endscreenSpeed;
	int framesUntillScreenIsCentered;
	private Vector2 endscreenSize = new Vector2(screenWidth/2,screenHeight/4*3);//	Vector 2 wird nur gebraucht
	// 																				um die beiden informationen
	// 																				gleichtzeitig zu benutzen
	private Vector2 endscreenTextPos;
	private Button endscreenShopButton;
	private Vector2 endscreenShopButtonPos;
	private boolean endscreenPressed= false;//fixt fehler beim zweimal drücken
	private int moneyGained=0;

	private Timer slowTimer = new Timer(0,()->{return false;});//um nullpointer zu verhindern einen temporären timer erzeugen//genutzt um Zeit für bestimmte zeit zu verlangsammen
	private final Timer shakeTimer = new Timer(26, ()->{//Timer für den Schüttel Effekt

			shaketimer--;
			if(currentScreen.equals("spiel")){//nur im Spiel shake verwenden, da im shop die Kamera unbewegt sein soll
				Vector2 randompos = new Vector2((Math.random()*100)-50,(Math.random()*100)-50);
				cameraPos = cameraPos.add(randompos);
			}
			if (shaketimer <= 0) {//reset wenn timer ausgelaufen oder getroffen
				shaketimer=3;
				return false;
			}else return true;
	});

    public Spielfeld() {
        setFocusable(true);
        setPreferredSize(prefSize);
        setLayout(null);//test
        
        initGame(); // zum Erstellen der Oberfläche (Ausgangszustand)
        startGame(); // Starten des Timers. Dieser ruft die Methode doOnTick() auf, in der die
        // Veränderungen passieren.

    }

    @Override
    public boolean isTimeSlowed() {
		if(timeMultiplyer<1)return true;
		return false;
    }

    @Override
    public void slowTime() {
		speedUpTimer.setFinished();//nicht mehr auf normale zeit setzen
		TimerManager.addTimer(slowingTimer);//verlangsamen
    }

    @Override
    public void normalTime() {
		slowingTimer.setFinished();//aufhören mit verlangsamen
		TimerManager.addTimer(speedUpTimer);//wieder beschleungigen
    	slowTimer.setFinished();//wenn auf zeit geslowed wurde die Zeit resetten
    }
	public static double getTimeMultiplyer() {
		return timeMultiplyer;
	}
    @Override
    public void slowTimeFor(int millis){
		slowTime();

		slowTimer = new Timer(millis,()->{//setzt nach einer angegebenen zeit die verlangsamung zurück
			normalTime();
			return false;
		});
		TimerManager.addTimer(slowTimer);
    }

    
    @Override
    public double getTimeSpeed() {
    	return timeMultiplyer;
    }
    
    
    private void initGame() {
    	/*
    	 * 			shop
    	 */
        try {
        	URL neutralURL = getClass().getResource("/images/lanze_temp.png");//TODO Bilder einfuegen
            URL pressedURL = getClass().getResource("/images/schwert_temp.png");
            URL startNeutralURL = getClass().getResource("/images/StartButton.png");
			URL startPressedURL = getClass().getResource("/images/StartButtonGedrueckt.png");
			URL shopURL = getClass().getResource("/images/Shop.png");
            URL seilURL = getClass().getResource("/images/Seil_temp.png");
            URL grapplingURL = getClass().getResource("/images/grappling_hook.png");
            
            if (neutralURL == null || pressedURL == null) {
                throw new RuntimeException("Button-Bilder nicht gefunden");
            }

            startButtonPressed = ImageIO.read(startPressedURL);
            startButtonNeutral = ImageIO.read(startNeutralURL);//TODO Bilder hinzufügen

			shopButton = ImageIO.read(shopURL);

            swordButtonNeutral = ImageIO.read(pressedURL);

            spearButtonNeutral = ImageIO.read(neutralURL);

            grapplingButtonNeutral= ImageIO.read(grapplingURL);

//            staubsaugerButtonPressed= ImageIO.read(pressedURL); nicht mehr verwendet, weil zu schwer zu steuern
//            staubsaugerButtonNeutral= ImageIO.read(staubSaugerURL);

            schwungSeilButtonPressed= ImageIO.read(pressedURL);
            schwungSeilButtonNeutral= ImageIO.read(seilURL);

        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
		
		//==========	Button	==========
		//erstellen
		startButton = new Button(new Vector2(prefSize.getWidth()/2,prefSize.getHeight()/4),192,48,startButtonPressed,startButtonNeutral,"Dieser Knopf startet das Spiel. Wenn er gedrückt wird fliegt der Spieler los und du musst dich mit deinen ausgewählten Waffen abstoßen um so weit wie möglich nach rechts zu kommen");
		leftUpgradeButton = new Button(new Vector2(prefSize.getWidth()/3,prefSize.getHeight()/2),200,20,swordButtonNeutral,"Das ist deine Waffe, die auf der linken Maustaste belegt ist. Wenn dieser Knopf gedrückt wird wird sie verbessert. Das Verbessern kostet Münzen, die für geflogene Distanz erhalten werden.");
		rightUpgradeButton = new Button(new Vector2(prefSize.getWidth()/3*2,prefSize.getHeight()/2),200,20,grapplingButtonNeutral,"Das ist deine Waffe, die auf dem rechten Maustaste belegt ist. Wenn dieser Knopf gedrückt wird wird sie verbessert. Das Verbessern kostet Münzen, die für geflogene Distanz erhalten werden.");
		
		swordButton			= new Button(new Vector2(prefSize.getWidth()/50,prefSize.getHeight()/(selectionButtons.length+2)*2),200,20,swordButtonNeutral,"Mit dem Schwert stößt sich der Spieler ab. Wähle es aus, indem du mit der Maustaste, mit der du es verwenden willst auf diesen Knopf drückst.");
		spearButton			= new Button(new Vector2(prefSize.getWidth()/50,prefSize.getHeight()/(selectionButtons.length+2)*3),200,20,spearButtonNeutral,"Mit dem Speer stößt sich der Spieler ab. Der Angriffsbereich ist kleiner, aber das Abstoßen stärker. Wähle ihn aus, indem du mit der Maustaste, mit der du ihn verwenden willst auf diesen Knopf drückst.");
	    grapplingButton		= new Button(new Vector2(prefSize.getWidth()/50,prefSize.getHeight()/(selectionButtons.length+2)*4),200,20,grapplingButtonNeutral,"Der Enterhaken wird zum heranziehen an den Gegner genutzt. Wähle ihn aus, indem du mit der Maustaste, mit der du ihn verwenden willst auf diesen Knopf drückst.");
	    //staubsaugerButton	= new Button(new Vector2(prefSize.getWidth()/50,prefSize.getHeight()/(selectionButtons.length+2)*5),200,20,staubsaugerButtonPressed,staubsaugerButtonNeutral); //Nicht mehr verwendet, weil zu schwer zu steuern
		schwungSeilButton	= new Button(new Vector2(prefSize.getWidth()/50,prefSize.getHeight()/(selectionButtons.length+2)*5),200,20,schwungSeilButtonNeutral,"Das Schwungseil wird zum Schwingen an Gegnern verwendet. Halte dazu die Maustaste Gedrückt. Wähle es aus, indem du mit der Maustaste, mit der du es verwenden willst auf diesen Knopf drückst.");
		shotgunButton		= new Button(new Vector2(prefSize.getWidth()/50,prefSize.getHeight()/(selectionButtons.length+2)*6),200,20,swordButtonNeutral,"Shotgun. Wähle sie aus, indem du mit der Maustaste, mit der du sie verwenden willst auf diesen Knopf drückst.");
		sniperButton		= new Button(new Vector2(prefSize.getWidth()/50,prefSize.getHeight()/(selectionButtons.length+2)*7),200,20,schwungSeilButtonNeutral,"Sniper. Wähle sie aus, indem du mit der Maustaste, mit der du sie verwenden willst auf diesen Knopf drückst.");


		endscreenShopButton	= new Button(new Vector2(prefSize.getWidth()/50,prefSize.getHeight()),192,48,shopButton,shopButton);
		//array für einfacheren hover effekt
		buttons = new Button[]{startButton, leftUpgradeButton, rightUpgradeButton, swordButton, spearButton, grapplingButton, schwungSeilButton, endscreenShopButton, shotgunButton, sniperButton};
		
        
        // Maus-Events (z.B. Klick) werden registriert und verarbeitet
        addMouseListener(this);
		addMouseMotionListener(this) ;

        
        
        spear	= new Spear(pointingJoint.getTransform());
        sword	= new Sword(pointingJoint.getTransform());
		shotgun = new Shotgun(pointingJoint.getTransform(),this);
		sniper 	= new Sniper(pointingJoint.getTransform(),this, this,this);
        grapple = new Grapplinghook(pointingJoint.getTransform(), this, this);//this ist der timecontroller/cameracontroller
        //staubsauger = new Staubsauger(pointingJoint.getTransform()); nicht meh verwendet weil zu schwer zu steuern
        schwungSeil = new SchwungSeil(pointingJoint.getTransform(), player, this, this);
        weapons = new Weapon[]{
    			sword,
    			spear,
    			grapple,
    			//staubsauger,
    			schwungSeil,
				shotgun,
				sniper
		};
        
        leftWeapon=sword;
        rightWeapon=grapple;
        
        //im shop starten
        currentScreen="shop";
        
        // Erzeugen eines Timers
        t = new javax.swing.Timer(13, new ActionListener() { // Timer, der alle timeSpeed ms die Methode doOnTick() aufruft normal ~60fps
            public void actionPerformed(ActionEvent e) {
                doOnTick();
            }
        });
    }

    private void resetGame() {
    	player.reset();
		drawPlayer=true;
    	currentScreen = "spiel";

		normalTime();

    	for(int i = 0; i < weapons.length; i++) if(weapons[i]!= null) {
    		weapons[i].reset();
    		System.out.println("waffe "+i+" geresettet");
    	}else System.out.println("waffe "+i+" ist null");

		//Gegner initialisieren & Löschen
		Areas.clear();

		for(int i = 0;i<2;i++) {
			Areas.add(new EnemyArea(i,this));
			Areas.get(i).generateEnemies();
		}

		currentArea[0] = Areas.get(0);
		currentArea[1] = Areas.get(1);

		isEnded=false;
    }
    
    
    private void startGame() {
        t.start(); // Timer wird gestartet
    }

    public void pauseGame() {
        t.stop(); // Timer wird pausiert
    }

    public void continueGame() {
        if (currentScreen.equals("spiel")) { // Spiel läuft nur weiter, wenn es nicht gestoppt ist, sondern pausiert wurde
            t.start();
        }
    }

    // Diese Methode wird in regelmäßigen Abständen vom Timer aufgerufen und sorgt für ein Spiel update
    private void doOnTick() {

		mausPos = JPanelMausPos.toCoordinate(); //Mausposition jeden Frame neu kalkulieren;


		screenHeight = this.getHeight();
    	screenWidth = this.getWidth();
    	
    	TimerManager.update(13*getTimeSpeed());
    	
        if (currentScreen.equals("spiel")) { // Spiel läuft

			//cursorX();

        	//Player
        	player.moveGameObject( timeMultiplyer);
        	cameraPos=cameraPos.lerp(player.getTransform().position.subtract(new Vector2(screenWidth/2,screenHeight/2)),0.1);//camera smooth folgen lassen

			int currScreenNumber =(int)player.getPosition().x()/AreaWidth;

			if(currScreenNumber+1>Areas.toArray().length-1){//immer vorausgenerieren
				Areas.add(new EnemyArea(currScreenNumber+1,this));
				Areas.get(currScreenNumber+1).generateEnemies();
			}

			if(currentArea[1].getXpos() == currScreenNumber) { //wenn der spieler auf einen neuen bereich kommt wird der alte ersetzt
				currentArea[0] = currentArea[1];
			}

			int screen = (int) player.getPosition().x() % AreaWidth;


			if (screen < (AreaWidth/2)	&& 	(currScreenNumber-1)>=0) {// spieler ist in der linken hälfte vom aktuellen gegnerbereich && es gibt einen bereich zum laden
				currentArea[1] = Areas.get(currScreenNumber - 1);//links
			}
			else{//der spieler geht nach rechts oder ist ganz links dann ist das ein fallback
				currentArea[1] = Areas.get(currScreenNumber + 1);//rechts
			}




			for(int i = 0; i<2;i++) {
				currentArea[i].update();
			}

        	
        //wenn spieler nach unten fällt
           if(player.getPosition().y()<0&&!isEnded) {// !isended das es nur einmal aufgerufen wird

			   normalTime();
        	   score= (int) player.getPosition().x();//berechnung score

        	   if(score>highscore)highscore=score;

			   moneyGained=score/1000;
			   money+=moneyGained;

			   isEnded=true;
			   drawPlayer=false;
			   leftWeapon.startCooldown();//Spieler kann nicht mehr attackieren

			   leftWeapon.hide();
			   rightWeapon.hide();

			   // definition vom rechteck das runterfällt.
        	   endscreenPanelfinaltopLeft = new Vector2(screenWidth/4,screenHeight/8);//finale position schon in JPanel
			   endscreenSize = new Vector2(screenWidth/2,screenHeight/4*3);//	Vector 2 wird nur gebraucht
			   // 																			um die beiden informationen
			   // 																			gleichtzeitig zu benutzen

			   endscreenSpeed = player.getTransform().speed;
			   endscreenSpeed = new Vector2(endscreenSpeed.x(),-endscreenSpeed.y()).reverse();// wegen jpanel in die andere richtung
			   framesUntillScreenIsCentered=200;
			   endscreenPaneltopLeft = endscreenPanelfinaltopLeft.add(endscreenSpeed.reverse().multiply(framesUntillScreenIsCentered));


			   // ab hier alles relativ zu endscreentopmiddle
			   endscreenTextPos = new Vector2(endscreenSize.x()/8,endscreenSize.y()/8);
			   endscreenShopButtonPos =new Vector2(endscreenSize.x()/8,endscreenSize.y()/8*7);



           }
		   if(isEnded){
			  // EndscreenTextPos=EndscreenTextPos.makeGlobal(endscreenPaneltopLeft);
			   leftWeapon.hide();
			   rightWeapon.hide();
			   if(framesUntillScreenIsCentered<100)cameraPos= new Vector2(0,-2000);//setzt die Kamera unter das Spielfeld


			   if(framesUntillScreenIsCentered>0){
				   endscreenPaneltopLeft = endscreenPaneltopLeft.add(endscreenSpeed);
				   endscreenShopButton.setPosition(endscreenShopButtonPos.makeGlobal(endscreenPaneltopLeft).toCoordinate());// ist hier für Buttonjump

			   }
			   framesUntillScreenIsCentered--;
			   if(endscreenPressed)endscreenShopButton.moveGameObject(3);//für den Buttonjump
		   }

        }
        if (currentScreen.equals( "shop")) {
        	cameraPos=new Vector2(0,0);
			cursorPlayer();
			spielerMausZeiger.moveJoint(new Transform(mausPos),2);
        }
		if (currentScreen.equals("arena")) arenaDoOnTick();

        repaint(); // ruft die paintComponent Methode auf, um das Spielfeld neu zu zeichnen
    }
	private void arenaDoOnTick(){
		player.moveGameObject( timeMultiplyer);

		if(player.getPosition().x()<0){
			player.setPosition(new Vector2(0,player.getPosition().y()));
			player.getTransform().speed = new Vector2(-player.getSpeed().x(),player.getSpeed().y());
		}
		if(player.getPosition().x()<screenWidth){
			player.setPosition(new Vector2(screenWidth,player.getPosition().y()));
			player.getTransform().speed = new Vector2(-player.getSpeed().x(),player.getSpeed().y());
		}
		if(player.getPosition().y()<0){
			player.setPosition(new Vector2(player.getPosition().x(),0));
			player.getTransform().speed = new Vector2(player.getSpeed().x(),-player.getSpeed().y());
		}
	}

	private void arenaPaint(Graphics2D g2d){ //Spieler und alles wird nicht angezeigt die mausabfragen müsssen acugh noch aktualisiert werden TODO
		if (isTimeSlowed()) {
			double zoomFactor = 1.125-getTimeMultiplyer()/8;//Berechnung für die Menge vom zoom
			g2d.translate(screenWidth / 2, screenHeight / 2);//mittelpunkt von g2d versetzen, sodass zoom in der mitte ist
			g2d.scale(zoomFactor, zoomFactor);//zoom
			g2d.translate(-screenWidth / 2, -screenHeight / 2);//g2d zurückpositionieren
		}
		//Player
		if(drawPlayer)player.paintMe(g2d);

		//Weapons
		if(leftWeapon != null)leftWeapon.paintMe(g2d);
		else System.err.println("leftweapon ist null");
		if(leftWeapon.getHitbox() != null) leftWeapon.getHitbox().paintMe(g2d);
		if(rightWeapon != null) {rightWeapon.paintMe(g2d);
			if(rightWeapon.getHitbox() != null) rightWeapon.getHitbox().paintMe(g2d);
		}
		else System.err.println("rightweapon ist null");

		for(int i = 0; i<2;i++) {
			currentArea[i].paintMe(g2d);
		}
		System.out.println("Arena Paint "+player.getPosition());
		drawSlowVignette(g2d,(int) screenWidth,(int) screenHeight,isTimeSlowed());
	}

	@Override
	public void shake() {
		TimerManager.addTimer(shakeTimer);
	}

	/**
	 * Schütelt die kamera mit einer bestimmten stärke
	 * @param strength standard 50
	 */
	@Override
	public void shake(double strength)
	{
		Timer strengthShakeTimer = new Timer(26, ()->{//Timer für den Schüttel Effekt

			shaketimer--;
			if(currentScreen.equals("spiel")){//nur im Spiel shake verwenden, da im shop die Kamera unbewegt sein soll
				Vector2 randompos = new Vector2((Math.random()*strength*2)-strength,(Math.random()*strength*2)-strength);
				cameraPos = cameraPos.add(randompos);
			}
			if (shaketimer <= 0) {//reset wenn timer ausgelaufen
				shaketimer=3;
				return false;
			}else return true;
		});

		TimerManager.addTimer(strengthShakeTimer);
	}


// quelle: https://xmlgraphics.apache.org/batik/javadoc/org/apache/batik/ext/awt/RadialGradientPaint.html
	public void drawSlowVignette(Graphics2D g2d, int width, int height, boolean isTimeSlowed) {
		double slowpercentage = ((1-getTimeMultiplyer())*100);//https://stackoverflow.com/questions/16656651/does-java-have-a-clamp-function/75707634#75707634 & https://stackoverflow.com/questions/16656651/does-java-have-a-clamp-function/75707634#75707634
		if(slowpercentage>100)slowpercentage=100;
		if(slowpercentage<0)slowpercentage=0;
		//Vignette
		float[] distance = {0.0f, 0.8f, 1.0f};
		Color[] colors = {
				new Color(0, 0, 0,0),        // durchsichtig für mitte
				new Color(0, 30, 100,(int)(slowpercentage/100*40)),    // Leichtes Blau
				new Color(0, 10, 50, (int)(slowpercentage/100*60))     // intensives Blau
		};

		RadialGradientPaint mask = new RadialGradientPaint(
				new Point((int) screenWidth/2, (int) screenHeight/2),
				(float)(width * 0.8), // Radius des Effekts
				distance,
				colors
		);

		g2d.setPaint(mask);
		g2d.fillRect(0, 0, width, height);
		g2d.setColor(Color.BLACK);//farbe resetten
	}

	@Override
    public void paintComponent(Graphics g) {

        super.paintComponent(g); // löscht das Spielfeld

        Graphics2D g2d = (Graphics2D) g.create();//das es sauber zurückgesetzt wird und das normal g von java unverändert bleibt

		// Um die Kanten des Objekts zu glätten
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if(currentScreen.equals("spiel")) { // Spiel läuft
			if (isTimeSlowed()) {
				double zoomFactor = 1.125-getTimeMultiplyer()/8;//Berechnung für die Menge vom zoom
				g2d.translate(screenWidth / 2, screenHeight / 2);//mittelpunkt von g2d versetzen, sodass zoom in der mitte ist
				g2d.scale(zoomFactor, zoomFactor);//zoom
				g2d.translate(-screenWidth / 2, -screenHeight / 2);//g2d zurückpositionieren
			}
        	Vector2 bodenLinks = new Vector2(0,0).toJPanel();
        	Vector2 bodenRechts = new Vector2(99999999,0).toJPanel();
        	//Boden
        	g2d.setColor(Color.red);
        	g2d.setStroke(new BasicStroke(5.0f));
        	g2d.drawLine((int) bodenLinks.x(), (int) bodenLinks.y(), (int) bodenRechts.x(), (int) bodenRechts.y());
        	g2d.setStroke(new BasicStroke());
        	g2d.setColor(Color.black);
        	//Player
        	if(drawPlayer)player.paintMe(g2d);

        	//Weapons
        	if(leftWeapon != null)leftWeapon.paintMe(g);
        	else System.err.println("leftweapon ist null");
        	if(leftWeapon.getHitbox() != null) leftWeapon.getHitbox().paintMe(g);
        	if(rightWeapon != null) {rightWeapon.paintMe(g);
        		if(rightWeapon.getHitbox() != null) rightWeapon.getHitbox().paintMe(g);
        	}
        	else System.err.println("rightweapon ist null");

			for(int i = 0; i<2;i++) {
				currentArea[i].paintMe(g2d);
			}

			drawSlowVignette(g2d,(int) screenWidth,(int) screenHeight,isTimeSlowed());

			if(isEnded){
				Vector2 endscreendrawTextPos = endscreenTextPos.makeGlobal(endscreenPaneltopLeft);
				g2d.drawRect((int) (endscreenPaneltopLeft.x()),(int)endscreenPaneltopLeft.y()
						,(int)endscreenSize.x(),(int)endscreenSize.y());
				g2d.drawString("Score: "+score,
						(int)endscreendrawTextPos.x(), (int)endscreendrawTextPos.y());

				g2d.drawString("Münzen gewonnen: "+moneyGained,
						(int)endscreendrawTextPos.x(), (int)endscreendrawTextPos.y()+20);

				endscreenShopButton.paintMe(g2d);
			}

		}

        if(currentScreen.equals("shop")){

        	g.drawString(("Score: "+score),(int) screenWidth/2,(int) screenHeight/3);
        	g.drawString(("Highscore: "+highscore),(int) screenWidth/2,(int) screenHeight/3 -20);

			g.drawString(("Münzen: "+money),(int) screenWidth/2,(int) screenHeight/3 +40);

        	startButton.paintMe(g2d);

        	leftUpgradeButton.paintMe(g2d);
        	rightUpgradeButton.paintMe(g2d);

        	g.drawString(("Level: "+leftWeapon.getLevel()),(int) leftUpgradeButton.getPosition().x(),(int) leftUpgradeButton.getPosition().y()+20);
			if(leftWeapon.getNextPrice()==-1)g.drawString("maximales Level erreicht",(int) leftUpgradeButton.getPosition().x()+70,(int) leftUpgradeButton.getPosition().y()+20);
			else g.drawString(("Verbesserungskosten: "+leftWeapon.getNextPrice()),(int) leftUpgradeButton.getPosition().x()+70,(int) leftUpgradeButton.getPosition().y()+20);

        	g.drawString(("Level: "+rightWeapon.getLevel()),(int) rightUpgradeButton.getPosition().x(),(int) rightUpgradeButton.getPosition().y()+20);
			if(rightWeapon.getNextPrice()==-1)g.drawString("maximales Level erreicht",(int) rightUpgradeButton.getPosition().x()+70,(int) rightUpgradeButton.getPosition().y()+20);
			else g.drawString(("Verbesserungskosten: "+rightWeapon.getNextPrice()),(int) rightUpgradeButton.getPosition().x()+70,(int) rightUpgradeButton.getPosition().y()+20);


			swordButton.paintMe(g2d);
        	spearButton.paintMe(g2d);
        	grapplingButton.paintMe(g2d);
        	//staubsaugerButton.paintMe(g2d); nicht mehr verwendet
        	schwungSeilButton.paintMe(g2d);
			shotgunButton.paintMe(g2d);
			sniperButton.paintMe(g2d);



			g2d.drawString(erklaerstring,(int) screenWidth/8, (int) screenHeight/10*9);
        }
		if(currentScreen.equals("arena"))arenaPaint(g2d);
		paintCursor(g2d);
		g2d.dispose();//das es sauber zurückgesetzt wird und das normal g von java unverändert bleibt
    }

	@Override
	public void mouseDragged(MouseEvent e) {
		JPanelMausPos = new Vector2(e);
		mausPos= new Vector2(e).toCoordinate();
	}

	@Override
	public void mouseMoved(MouseEvent e) {//für hovern
		JPanelMausPos = new Vector2(e);

		pointingJoint.setPointingPosition(mausPos);
		boolean didCollide = false;
		for(Button button : buttons) {
			if (button.getHitbox().collides(mausPos)) {
				button.rotate(Math.PI / 32);
				erklaerstring = button.getAusgabe();
				didCollide = true;
			} else {
				button.rotate(0);
			}
		}
		if(!didCollide)erklaerstring = "";
	}
    // Diese Methoden müssen implementiert werden, da die Klasse das MouseListener Interface implementiert
    // Es werden nur die Methoden genutzt, die benötigt werden. Die anderen bleiben leer.
    @Override
    public void mouseClicked(MouseEvent arg0) {}

    @Override
    public void mouseEntered(MouseEvent arg0){}

    @Override
    public void mouseExited(MouseEvent arg0) {}

    @Override
    public void mousePressed(MouseEvent arg0) {

		Vector2 mouseScreenPos = new Vector2(arg0).toCoordinate();
		if (currentScreen.equals("spiel")) {

			ArrayList<Enemy> allEnemies = new ArrayList<Enemy>(currentArea[0].getEnemies()); //kombiniert alle Gegner in eine Arraylist, das die Attack methode nur einmal aufgerufen wird.
			allEnemies.addAll(currentArea[1].getEnemies());//Quelle https://docs.oracle.com/javase/8/docs/api/java/util/ArrayList.html

			if (arg0.getButton() == 3) //rechtsklick
			{
				//=========== Angriffsprüfung ======================
				rightWeapon.attack(mouseScreenPos, allEnemies, new WeaponHitListener() {
					//implementation von Hitlistener, sodass der Spieler rückstoß kriegen kann, ohne mitgegeben zu werden.
					@Override
					public void onHit(Vector2 knockback) {
						player.addSpeed(knockback);
					}

					@Override
					public void onMiss() {
					}
				});
			}
			if (arg0.getButton() == 1) //linksklick
			{
				//=========== Angriffsprüfung ======================
				leftWeapon.attack(mouseScreenPos, allEnemies, new WeaponHitListener() {
					//implementation von Hitlistener, sodass der Spieler rückstoß kriegen kann, ohne mitgegeben zu werden.
					@Override
					public void onHit(Vector2 knockback) {
						player.addSpeed(knockback);
					}

					@Override
					public void onMiss() {}
				});
			}
		}
    	if(currentScreen.equals("spiel")&&isEnded){

			if(endscreenShopButton.press(new Vector2(arg0).toCoordinate())&&!endscreenPressed){
				endscreenPressed=true;
				endscreenShopButton.addSpeed(new Vector2(Math.random()*10,Math.random()*10));
				TimerManager.addTimer(new Timer(1000,() -> {
							currentScreen = "shop";
							endscreenPressed=false;
							return false;
				}));

			}
		}
    	if(currentScreen.equals("shop")) {

    		if(startButton.press(mouseScreenPos)) {
    			TimerManager.addTimer(new Timer(100,()->{
					cursorX();
					resetGame();
					return false;
				}));

    		}
    		
    		if(leftUpgradeButton.press(mouseScreenPos)) {
    			money-=leftWeapon.levelUp(money);
    		}
    		
    		if(rightUpgradeButton.press(mouseScreenPos)) {
    			money-=rightWeapon.levelUp(money);
    		}
    		
    		if(arg0.getButton()==1) { //linksklick
    			if(swordButton.press(mouseScreenPos)) {
    				leftUpgradeButton.setneutral(swordButton.getneutral());
    				leftUpgradeButton.setpressed(swordButton.getpressed());
    				leftWeapon=sword;
					leftUpgradeButton.refresh();
    			}
    			if(spearButton.press(mouseScreenPos)) {
    				leftUpgradeButton.setneutral(spearButton.getneutral());
    				leftUpgradeButton.setpressed(spearButton.getpressed());
    				leftWeapon = spear;
					leftUpgradeButton.refresh();
    			}
    			if(grapplingButton.press(mouseScreenPos)) {
    				leftUpgradeButton.setneutral(grapplingButton.getneutral());
    				leftUpgradeButton.setpressed(grapplingButton.getpressed());
    				leftWeapon = grapple;
					leftUpgradeButton.refresh();
    			}
    		//	if(staubsaugerButton.press(mouseScreenPos)) {
    		//		leftUpgradeButton.setneutral(staubsaugerButton.getneutral());
    		//		leftUpgradeButton.setpressed(staubsaugerButton.getpressed());
    		//		leftWeapon = staubsauger;
    		//	}
    			if(schwungSeilButton.press(mouseScreenPos)) {
    				leftUpgradeButton.setneutral(schwungSeilButton.getneutral());
    				leftUpgradeButton.setpressed(schwungSeilButton.getpressed());
    				leftWeapon = schwungSeil;
					leftUpgradeButton.refresh();
    			}
				if(shotgunButton.press(mouseScreenPos)) {
					leftUpgradeButton.setneutral(shotgunButton.getneutral());
					leftUpgradeButton.setpressed(shotgunButton.getpressed());
					leftWeapon=shotgun;
					leftUpgradeButton.refresh();
				}
				if(sniperButton.press(mouseScreenPos)) {
					leftUpgradeButton.setneutral(sniperButton.getneutral());
					leftUpgradeButton.setpressed(sniperButton.getpressed());
					leftWeapon=sniper;
					leftUpgradeButton.refresh();
				}
    		}
    		if(arg0.getButton()==3) { //rechtsklick
    			if(swordButton.press(mouseScreenPos)) {
    				rightUpgradeButton.setneutral(swordButton.getneutral());
    				rightUpgradeButton.setpressed(swordButton.getpressed());
    				rightWeapon=sword;
					rightUpgradeButton.refresh();
    			}
    			if(spearButton.press(mouseScreenPos)) {
    				rightUpgradeButton.setneutral(spearButton.getneutral());
    				rightUpgradeButton.setpressed(spearButton.getpressed());
    				rightWeapon = spear;
					rightUpgradeButton.refresh();
    			}
    			if(grapplingButton.press(mouseScreenPos)) {
    				rightUpgradeButton.setneutral(grapplingButton.getneutral());
    				rightUpgradeButton.setpressed(grapplingButton.getpressed());
    				rightWeapon = grapple;
					rightUpgradeButton.refresh();
    			}
    		//	if(staubsaugerButton.press(mouseScreenPos)) {
    		//		rightUpgradeButton.setneutral(staubsaugerButton.getneutral());
    		//		rightUpgradeButton.setpressed(staubsaugerButton.getpressed());
    		//		rightWeapon = staubsauger;
    		//	}
    			if(schwungSeilButton.press(mouseScreenPos)) {
    				rightUpgradeButton.setneutral(schwungSeilButton.getneutral());
    				rightUpgradeButton.setpressed(schwungSeilButton.getpressed());
    				rightWeapon = schwungSeil;
					rightUpgradeButton.refresh();
    			}
				if(shotgunButton.press(mouseScreenPos)) {
					rightUpgradeButton.setneutral(shotgunButton.getneutral());
					rightUpgradeButton.setpressed(shotgunButton.getpressed());
					rightWeapon=shotgun;
					rightUpgradeButton.refresh();
				}
				if(sniperButton.press(mouseScreenPos)) {
					rightUpgradeButton.setneutral(sniperButton.getneutral());
					rightUpgradeButton.setpressed(sniperButton.getpressed());
					rightWeapon=sniper;
					rightUpgradeButton.refresh();
				}
    		}
    	}

    	
    }

    @Override
    public void mouseReleased(MouseEvent arg0){ // wird aufgerufen, wenn die Maustaste losgelassen wird

		if(arg0.getButton()==3) //rechtsklick
		{
			rightWeapon.clickReleased(new Vector2(arg0).toCoordinate());
		}
		if(arg0.getButton()==1) { //linksklick
			leftWeapon.clickReleased(new Vector2(arg0).toCoordinate());
		}
    }

	@Override
	public void giveMunition(double munition) {
		for(Weapon weapon: weapons) weapon.addMunition(munition);
	}

	@Override
	public void cursorPlayer() {
		this.setCursor(blankCursor);
		cursor = "Player";
	}

	@Override
	public void cursorSniper(double sichtbarkeit) {
		this.setCursor(blankCursor);
		cursor = "Sniper";
		sniperCursorSichtbarkeit = sichtbarkeit;
	}

	@Override
	public void cursorX() {
		cursor = "X";
		this.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
	}

	@Override
	public void paintCursor(Graphics2D g2d) {
		if(cursor.equals("Player")) {
			spielerMausZeiger.paintMe(g2d);
		}
		if(cursor.equals("Sniper")){
			Vector2 Jmaus = mausPos.toJPanel();
			g2d.drawOval((int)(Jmaus.x()-25),(int)(Jmaus.y()-25),50,50);
			g2d.drawLine((int)(Jmaus.x()-25),(int)(Jmaus.y()),(int)(Jmaus.x()+25),(int)(Jmaus.y()));
			g2d.drawLine((int)(Jmaus.x()),(int)(Jmaus.y()+25),(int)(Jmaus.x()),(int)(Jmaus.y()-25));

			float[] distance = { 0f, 1.0f};
			Color[] colors = {
					new Color(0, 0, 0,0),        // durchsichtig für mitte
					new Color(0, 0, 0,(int)sniperCursorSichtbarkeit),    // Leichtes Blau
			};

			RadialGradientPaint mask = new RadialGradientPaint(
					new Point((int) Jmaus.x(), (int) Jmaus.y()),
					(float)(50), // Radius des Effekts
					distance,
					colors
			);
			g2d.setPaint(mask);
			g2d.fillRect(0, 0,(int) screenWidth,(int) screenHeight);
			
		}
		if(cursor.equals("X")){}


	}
}